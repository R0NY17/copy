package de.fhdo.bottledrop.warehousesupply.api;

import de.fhdo.bottledrop.warehousesupply.application.service.WarehouseService;
import de.fhdo.bottledrop.warehousesupply.domain.model.EmptiesTransfer;
import de.fhdo.bottledrop.warehousesupply.domain.model.RefillRequest;
import de.fhdo.bottledrop.warehousesupply.domain.model.Warehouse;
import de.fhdo.bottledrop.warehousesupply.domain.model.WarehouseStockItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    @Autowired private WarehouseService warehouseService;

    @GetMapping
    public List<Warehouse> getAllWarehouses() {
        return warehouseService.getAllWarehouses();
    }

    @PostMapping
    public Warehouse createWarehouse(@RequestBody WarehouseRequest request) {
        return warehouseService.createWarehouse(request.getName(), request.getLocation());
    }

    @PostMapping("/{warehouseId}/stock")
    public WarehouseStockItem addStock(
            @PathVariable @NonNull String warehouseId,
            @RequestBody StockRequest request) {
        return warehouseService.addStock(
                warehouseId,
                request.getBeverageTypeId(),
                request.getQuantity());
    }

    @PostMapping("/{warehouseId}/empties")
    public EmptiesTransfer receiveEmpties(
            @PathVariable @NonNull String warehouseId,
            @RequestBody EmptiesTransferRequest request) {
        return warehouseService.recordEmptiesTransfer(
                warehouseId,
                request.getSourceBottleDropPointId(),
                request.getQuantity());
    }

    @PostMapping("/{warehouseId}/refill-requests")
    public RefillRequest createRefillRequest(
            @PathVariable @NonNull String warehouseId,
            @RequestBody RefillRequestRequest request) {
        return warehouseService.createRefillRequest(
                warehouseId,
                request.getBarId(),
                request.getBeverageTypeId(),
                request.getRequestedQuantity());
    }

    @PostMapping("/{warehouseId}/refill-requests/{requestId}/process")
    public RefillRequest processRefillRequest(
            @PathVariable @NonNull String warehouseId,
            @PathVariable @NonNull String requestId) {
        return warehouseService.processRefillRequest(warehouseId, requestId);
    }

    @GetMapping("/refill-requests")
    public List<RefillRequest> getAllRefillRequests() {
        return warehouseService.getAllRefillRequests();
    }

    public static class WarehouseRequest {
        private String name;
        private String location;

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
    }

    public static class StockRequest {
        @NonNull private String beverageTypeId;
        private int quantity;

        @NonNull
        public String getBeverageTypeId() {
            return beverageTypeId;
        }

        public void setBeverageTypeId(@NonNull String beverageTypeId) {
            this.beverageTypeId = beverageTypeId;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }

    public static class EmptiesTransferRequest {
        private String sourceBottleDropPointId;
        private int quantity;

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
    }

    public static class RefillRequestRequest {
        private String barId;
        private String beverageTypeId;
        private int requestedQuantity;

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
            this.beverageTypeId = beverageTypeId;
        }

        public int getRequestedQuantity() {
            return requestedQuantity;
        }

        public void setRequestedQuantity(int requestedQuantity) {
            this.requestedQuantity = requestedQuantity;
        }
    }
}