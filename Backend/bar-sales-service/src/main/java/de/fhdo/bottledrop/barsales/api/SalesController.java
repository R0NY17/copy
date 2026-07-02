package de.fhdo.bottledrop.barsales.api;
import de.fhdo.bottledrop.barsales.application.service.SalesService;
import de.fhdo.bottledrop.barsales.domain.model.Purchase;
import de.fhdo.bottledrop.barsales.domain.model.PurchaseItem;
import de.fhdo.bottledrop.barsales.domain.model.RefillRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/sales")
public class SalesController {
    @Autowired private SalesService salesService;
    @PostMapping("/purchase")
    public ResponseEntity<?> buyBeverages(@RequestBody PurchaseRequest request) {
        try {
            List<PurchaseItem> items = request.getItems().stream()
                .map(i -> new PurchaseItem(i.getBeverageTypeId(), i.getQuantity(), i.getUnitPrice()))
                .collect(Collectors.toList());
            Purchase purchase = salesService.buyBeverages(request.getBarId(), request.getVisitorId(), items);
            return ResponseEntity.ok(purchase);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/purchases")
    public List<Purchase> getAllPurchases() { return salesService.getAllPurchases(); }
    @GetMapping("/refill-requests")
    public List<RefillRequest> getAllRefillRequests() { return salesService.getAllRefillRequests(); }
    public static class PurchaseRequest {
        private String barId; private String visitorId; private List<PurchaseItemRequest> items;
        public String getBarId() { return barId; } public void setBarId(String barId) { this.barId = barId; }
        public String getVisitorId() { return visitorId; } public void setVisitorId(String visitorId) { this.visitorId = visitorId; }
        public List<PurchaseItemRequest> getItems() { return items; } public void setItems(List<PurchaseItemRequest> items) { this.items = items; }
    }
    public static class PurchaseItemRequest {
        private String beverageTypeId; private int quantity; private double unitPrice;
        public String getBeverageTypeId() { return beverageTypeId; } public void setBeverageTypeId(String beverageTypeId) { this.beverageTypeId = beverageTypeId; }
        public int getQuantity() { return quantity; } public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getUnitPrice() { return unitPrice; } public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    }
}
