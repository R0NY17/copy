package de.fhdo.bottledrop.warehousesupply.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class SupplyDispatch {

    public enum Status {
        CREATED,
        SENT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String refillRequestId;
    private String barId;
    private String beverageTypeId;
    private int quantity;

    @Enumerated(EnumType.STRING)
    private Status status = Status.CREATED;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    @JsonIgnore
    private Warehouse warehouse;

    public SupplyDispatch() {}

    public SupplyDispatch(String barId, String beverageTypeId, int quantity) {
        this.barId = barId;
        this.beverageTypeId = beverageTypeId != null ? beverageTypeId.trim() : null;
        this.quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRefillRequestId() {
        return refillRequestId;
    }

    public void setRefillRequestId(String refillRequestId) {
        this.refillRequestId = refillRequestId;
    }

    public String getBarId() {
        return barId;
    }

    public void setBarId(String barId) {
        this.barId = barId;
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

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }
}