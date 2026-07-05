package de.fhdo.bottledrop.warehousesupply.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class WarehouseStockItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String beverageTypeId;
    private int quantity;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    @JsonIgnore
    private Warehouse warehouse;

    public WarehouseStockItem() {}

    public WarehouseStockItem(String beverageTypeId, int quantity) {
        this.beverageTypeId = beverageTypeId != null ? beverageTypeId.trim() : null;
        this.quantity = quantity;
    }

    public void increaseQuantity(int amount) {
        this.quantity += amount;
    }

    public void decreaseQuantity(int amount) {
        this.quantity -= amount;
        if (this.quantity < 0) {
            this.quantity = 0;
        }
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

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }
}