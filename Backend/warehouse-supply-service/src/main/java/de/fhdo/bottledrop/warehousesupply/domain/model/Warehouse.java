package de.fhdo.bottledrop.warehousesupply.domain.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;
    private String location;

    private int emptyBottleStock;

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WarehouseStockItem> stockItems = new ArrayList<>();

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RefillRequest> refillRequests = new ArrayList<>();

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupplyDispatch> supplyDispatches = new ArrayList<>();

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmptiesTransfer> emptiesTransfers = new ArrayList<>();

    public Warehouse() {}

    public Warehouse(String name, String location) {
        this.name = name;
        this.location = location;
    }

    public void addStockItem(WarehouseStockItem item) {
        stockItems.add(item);
        item.setWarehouse(this);
    }

    public void addRefillRequest(RefillRequest request) {
        refillRequests.add(request);
        request.setWarehouse(this);
    }

    public void addSupplyDispatch(SupplyDispatch dispatch) {
        supplyDispatches.add(dispatch);
        dispatch.setWarehouse(this);
    }

    public void addEmptiesTransfer(EmptiesTransfer transfer) {
        emptiesTransfers.add(transfer);
        transfer.setWarehouse(this);
    }

    public void increaseEmptyBottleStock(int quantity) {
        this.emptyBottleStock += quantity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getEmptyBottleStock() {
        return emptyBottleStock;
    }

    public void setEmptyBottleStock(int emptyBottleStock) {
        this.emptyBottleStock = emptyBottleStock;
    }

    public List<WarehouseStockItem> getStockItems() {
        return stockItems;
    }

    public void setStockItems(List<WarehouseStockItem> stockItems) {
        this.stockItems = stockItems;
    }

    public List<RefillRequest> getRefillRequests() {
        return refillRequests;
    }

    public void setRefillRequests(List<RefillRequest> refillRequests) {
        this.refillRequests = refillRequests;
    }

    public List<SupplyDispatch> getSupplyDispatches() {
        return supplyDispatches;
    }

    public void setSupplyDispatches(List<SupplyDispatch> supplyDispatches) {
        this.supplyDispatches = supplyDispatches;
    }

    public List<EmptiesTransfer> getEmptiesTransfers() {
        return emptiesTransfers;
    }

    public void setEmptiesTransfers(List<EmptiesTransfer> emptiesTransfers) {
        this.emptiesTransfers = emptiesTransfers;
    }
}