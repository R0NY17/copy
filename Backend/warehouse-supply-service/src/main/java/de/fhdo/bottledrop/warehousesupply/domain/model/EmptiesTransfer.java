package de.fhdo.bottledrop.warehousesupply.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class EmptiesTransfer {

    public enum Status {
        RECEIVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String sourceBottleDropPointId;
    private int quantity;

    @Enumerated(EnumType.STRING)
    private Status status = Status.RECEIVED;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    @JsonIgnore
    private Warehouse warehouse;

    public EmptiesTransfer() {}

    public EmptiesTransfer(String sourceBottleDropPointId, int quantity) {
        this.sourceBottleDropPointId = sourceBottleDropPointId;
        this.quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSourceBottleDropPointId() {
        return sourceBottleDropPointId;
    }

    public void setSourceBottleDropPointId(String sourceBottleDropPointId) {
        this.sourceBottleDropPointId = sourceBottleDropPointId;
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