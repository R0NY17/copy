package de.fhdo.bottledrop.barsales.application.service;

import de.fhdo.bottledrop.barsales.domain.model.Bar;
import de.fhdo.bottledrop.barsales.domain.model.BarStockItem;
import de.fhdo.bottledrop.barsales.domain.repository.BarRepository;
import de.fhdo.bottledrop.barsales.domain.repository.BarStockItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class BarService {
    @Autowired
    private BarRepository barRepository;
    @Autowired
    private BarStockItemRepository barStockItemRepository;
    @Autowired
    private de.fhdo.bottledrop.barsales.domain.repository.RefillRequestRepository refillRequestRepository;

    @Transactional
    public Bar setupBar(String name, String location) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Bar name cannot be empty");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Bar location cannot be empty");
        }
        Bar bar = new Bar(name, location);
        return barRepository.save(bar);
    }

    public List<Bar> getAllBars() {
        return barRepository.findAll();
    }

    @Transactional
    public BarStockItem addStock(@NonNull String barId, @NonNull String beverageTypeId, int quantity,
            int refillThreshold, int maxCapacity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to add must be strictly positive");
        }
        if (refillThreshold < 0) {
            throw new IllegalArgumentException("Refill threshold cannot be negative");
        }
        if (maxCapacity <= 0) {
            maxCapacity = 500; // Default capacity if bartender doesn't provide it
        }
        Bar bar = barRepository.findById(barId).orElseThrow(() -> new IllegalArgumentException("Bar not found"));
        Optional<BarStockItem> existingItemOpt = barStockItemRepository.findByBarIdAndBeverageTypeId(barId,
                beverageTypeId);
        BarStockItem item;
        if (existingItemOpt.isPresent()) {
            item = existingItemOpt.get();
            item.setQuantity(item.getQuantity() + quantity);
            item.setRefillThreshold(refillThreshold);
            item.setMaxCapacity(maxCapacity);
        } else {
            item = new BarStockItem(beverageTypeId, quantity, refillThreshold, maxCapacity);
            bar.addStockItem(item);
        }
        return barStockItemRepository.save(item);
    }

    @Transactional
    public BarStockItem receiveStock(@NonNull String barId, @NonNull String beverageTypeId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to receive must be strictly positive");
        }
        BarStockItem item = barStockItemRepository.findByBarIdAndBeverageTypeId(barId, beverageTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Stock item not found"));
        item.setQuantity(item.getQuantity() + quantity);
        
        java.util.List<de.fhdo.bottledrop.barsales.domain.model.RefillRequest> requests = refillRequestRepository.findByBarId(barId);
        requests.stream()
                .filter(r -> r.getBeverageTypeId().equals(beverageTypeId) && "CREATED".equals(r.getStatus()))
                .forEach(r -> {
                    r.setStatus("FULFILLED");
                    r.setProcessedAt(java.time.LocalDateTime.now());
                    refillRequestRepository.save(r);
                });

        return barStockItemRepository.save(item);
    }
}
