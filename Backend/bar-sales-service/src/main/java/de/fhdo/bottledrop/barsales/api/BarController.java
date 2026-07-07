package de.fhdo.bottledrop.barsales.api;
import de.fhdo.bottledrop.barsales.application.service.BarService;
import de.fhdo.bottledrop.barsales.domain.model.Bar;
import de.fhdo.bottledrop.barsales.domain.model.BarStockItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/bars")
public class BarController {
    @Autowired private BarService barService;
    @GetMapping
    public List<Bar> getAllBars() { return barService.getAllBars(); }
    @PostMapping
    public Bar createBar(@RequestBody BarRequest request) { return barService.setupBar(request.getName(), request.getLocation()); }
    @PostMapping("/{id}/stock")
    public BarStockItem addStock(@PathVariable @NonNull String id, @RequestBody StockRequest request) {
        return barService.addStock(id, request.getBeverageTypeId(), request.getQuantity(), request.getRefillThreshold(), request.getMaxCapacity());
    }
    @PostMapping("/{id}/stock/receive")
    public BarStockItem receiveStock(@PathVariable @NonNull String id, @RequestBody StockRequest request) {
        return barService.receiveStock(id, request.getBeverageTypeId(), request.getQuantity());
    }
    public static class BarRequest {
        private String name; private String location;
        public String getName() { return name; } public void setName(String name) { this.name = name; }
        public String getLocation() { return location; } public void setLocation(String location) { this.location = location; }
    }
    public static class StockRequest {
        @NonNull private String beverageTypeId; private int quantity; private int refillThreshold; private int maxCapacity;
        @NonNull public String getBeverageTypeId() { return beverageTypeId; } public void setBeverageTypeId(@NonNull String beverageTypeId) { this.beverageTypeId = beverageTypeId; }
        public int getQuantity() { return quantity; } public void setQuantity(int quantity) { this.quantity = quantity; }
        public int getRefillThreshold() { return refillThreshold; } public void setRefillThreshold(int refillThreshold) { this.refillThreshold = refillThreshold; }
        public int getMaxCapacity() { return maxCapacity; } public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public org.springframework.http.ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException e) {
        return org.springframework.http.ResponseEntity.badRequest().body(e.getMessage());
    }
}
