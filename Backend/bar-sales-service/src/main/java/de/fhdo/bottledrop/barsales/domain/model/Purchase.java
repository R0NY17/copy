package de.fhdo.bottledrop.barsales.domain.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String barId;
    private String visitorId;
    private LocalDateTime timestamp;
    private double totalPrice;
    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseItem> purchasedItems = new ArrayList<>();
    public Purchase() {}
    public Purchase(String barId, String visitorId) {
        this.barId = barId;
        this.visitorId = visitorId;
        this.timestamp = LocalDateTime.now();
        this.totalPrice = 0.0;
    }
    public void addItem(PurchaseItem item) {
        purchasedItems.add(item);
        item.setPurchase(this);
        this.totalPrice += item.getSubtotal();
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
    public String getBarId() {
        return barId;
    }

    public void setBarId(String barId) {
        this.barId = barId;
    }
    public String getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    public List<PurchaseItem> getPurchasedItems() {
        return purchasedItems;
    }

    public void setPurchasedItems(List<PurchaseItem> purchasedItems) {
        this.purchasedItems = purchasedItems;
    }
}
