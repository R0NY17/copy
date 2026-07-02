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
    @Autowired private BarRepository barRepository;
    @Autowired private BarStockItemRepository barStockItemRepository;
    @Transactional
    public Bar setupBar(String name, String location) {
        Bar bar = new Bar(name, location);
        return barRepository.save(bar);
    }
    public List<Bar> getAllBars() { return barRepository.findAll(); }

    @Transactional
    public BarStockItem addStock(@NonNull String barId, @NonNull String beverageTypeId, int quantity, int refillThreshold) {
        Bar bar = barRepository.findById(barId).orElseThrow(() -> new IllegalArgumentException("Bar not found"));
        Optional<BarStockItem> existingItemOpt = barStockItemRepository.findByBarIdAndBeverageTypeId(barId, beverageTypeId);
        BarStockItem item;
        if (existingItemOpt.isPresent()) {
            item = existingItemOpt.get();
            item.setQuantity(item.getQuantity() + quantity);
            item.setRefillThreshold(refillThreshold);
        } else {
            item = new BarStockItem(beverageTypeId, quantity, refillThreshold);
            bar.addStockItem(item);
        }
        return barStockItemRepository.save(item);
    }
}
