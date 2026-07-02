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
    @Transactional
    public Purchase buyBeverages(String barId, String visitorId, List<PurchaseItem> items) {
        Purchase purchase = new Purchase(barId, visitorId);
        for (PurchaseItem item : items) {
            BarStockItem stock = barStockItemRepository.findByBarIdAndBeverageTypeId(barId, item.getBeverageTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("Beverage not available"));
            if (stock.getQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock");
            }
            stock.reduceQuantity(item.getQuantity());
            barStockItemRepository.save(stock);
            purchase.addItem(item);
            if (stock.isBelowThreshold()) {
                createRefillRequestIfNotExists(barId, item.getBeverageTypeId());
            }
        }
        return purchaseRepository.save(purchase);
    }
    private void createRefillRequestIfNotExists(String barId, String beverageTypeId) {
        List<RefillRequest> existingRequests = refillRequestRepository.findByBarId(barId);
        boolean hasPending = existingRequests.stream()
                .anyMatch(r -> r.getBeverageTypeId().equals(beverageTypeId) && "CREATED".equals(r.getStatus()));
        if (!hasPending) {
            RefillRequest request = new RefillRequest(barId, beverageTypeId, 100);
            refillRequestRepository.save(request);
        }
    }
    public List<Purchase> getAllPurchases() { return purchaseRepository.findAll(); }
    public List<RefillRequest> getAllRefillRequests() { return refillRequestRepository.findAll(); }
}
