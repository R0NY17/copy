package de.fhdo.bottledrop.barsales.domain.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
public class PurchaseItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String beverageTypeId;
    private int quantity;
    private double unitPrice;
    private double subtotal;
    @ManyToOne
    @JoinColumn(name = "purchase_id")
    @JsonIgnore
    private Purchase purchase;
    public PurchaseItem() {}
    public PurchaseItem(String beverageTypeId, int quantity, double unitPrice) {
        this.beverageTypeId = beverageTypeId != null ? beverageTypeId.trim() : null;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
    public String getBeverageTypeId() {
        return beverageTypeId;
    }

    public void setBeverageTypeId(String beverageTypeId) {
        this.beverageTypeId = beverageTypeId != null ? beverageTypeId.trim() : null;
    }
    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }
    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
    public Purchase getPurchase() {
        return purchase;
    }

    public void setPurchase(Purchase purchase) {
        this.purchase = purchase;
    }
}
