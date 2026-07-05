package de.fhdo.bottledrop.barsales.domain.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class BarStockItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String beverageTypeId;
    private int quantity;
    private int refillThreshold;
    private int maxCapacity;

    @ManyToOne
    @JoinColumn(name = "bar_id")
    @JsonIgnore
    private Bar bar;

    public BarStockItem() {}

    public BarStockItem(String beverageTypeId, int quantity, int refillThreshold, int maxCapacity) {
        this.beverageTypeId = beverageTypeId != null ? beverageTypeId.trim() : null;
        this.quantity = quantity;
        this.refillThreshold = refillThreshold;
        this.maxCapacity = maxCapacity;
    }

    public void reduceQuantity(int amount) {
        this.quantity -= amount;
        if (this.quantity < 0) this.quantity = 0;
    }

    public boolean isBelowThreshold() {
        return this.quantity < this.refillThreshold;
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
    public int getRefillThreshold() {
        return refillThreshold;
    }

    public void setRefillThreshold(int refillThreshold) {
        this.refillThreshold = refillThreshold;
    }
    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }
    public Bar getBar() {
        return bar;
    }

    public void setBar(Bar bar) {
        this.bar = bar;
    }
}
