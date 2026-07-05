package de.fhdo.bottledrop.barsales.application.service;
import de.fhdo.bottledrop.barsales.domain.model.*;
import de.fhdo.bottledrop.barsales.domain.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class SalesService {
    @Autowired private PurchaseRepository purchaseRepository;
    @Autowired private BarStockItemRepository barStockItemRepository;
    @Autowired private RefillRequestRepository refillRequestRepository;
    @Autowired private de.fhdo.bottledrop.barsales.integration.WarehouseClient warehouseClient;
    @Transactional
    public Purchase buyBeverages(String barId, String visitorId, List<PurchaseItem> items) {
        Purchase purchase = new Purchase(barId, visitorId);
        for (PurchaseItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Purchase quantity must be greater than zero");
            }
            if (item.getUnitPrice() < 0) {
                throw new IllegalArgumentException("Unit price cannot be negative");
            }
            BarStockItem stock = barStockItemRepository.findByBarIdAndBeverageTypeId(barId, item.getBeverageTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("Beverage not available"));
            if (stock.getQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock");
            }
            stock.reduceQuantity(item.getQuantity());
            barStockItemRepository.save(stock);
            purchase.addItem(item);
            if (stock.isBelowThreshold()) {
                createRefillRequestIfNotExists(barId, item.getBeverageTypeId(), stock);
            }
        }
        return purchaseRepository.save(purchase);
    }
    private void createRefillRequestIfNotExists(String barId, String beverageTypeId, BarStockItem stock) {
        List<RefillRequest> existingRequests = refillRequestRepository.findByBarId(barId);
        boolean hasPending = existingRequests.stream()
                .anyMatch(r -> r.getBeverageTypeId().equals(beverageTypeId) && "CREATED".equals(r.getStatus()));
        if (!hasPending) {
            int refillAmount = stock.getMaxCapacity() - stock.getQuantity();
            if (refillAmount <= 0) refillAmount = 100; // Fallback just in case maxCapacity is misconfigured
            RefillRequest request = new RefillRequest(barId, beverageTypeId, refillAmount);
            refillRequestRepository.save(request);
            
            // Integrate with warehouse service via Circuit Breaker
            warehouseClient.requestRefill(barId, beverageTypeId, refillAmount);
        }
    }
    public List<Purchase> getAllPurchases() { return purchaseRepository.findAll(); }
    public List<RefillRequest> getAllRefillRequests() { return refillRequestRepository.findAll(); }
}
