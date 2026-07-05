package de.fhdo.bottledrop.warehousesupply.application.service;

import de.fhdo.bottledrop.warehousesupply.domain.model.EmptiesTransfer;
import de.fhdo.bottledrop.warehousesupply.domain.model.RefillRequest;
import de.fhdo.bottledrop.warehousesupply.domain.model.SupplyDispatch;
import de.fhdo.bottledrop.warehousesupply.domain.model.Warehouse;
import de.fhdo.bottledrop.warehousesupply.domain.model.WarehouseStockItem;
import de.fhdo.bottledrop.warehousesupply.domain.repository.EmptiesTransferRepository;
import de.fhdo.bottledrop.warehousesupply.domain.repository.RefillRequestRepository;
import de.fhdo.bottledrop.warehousesupply.domain.repository.SupplyDispatchRepository;
import de.fhdo.bottledrop.warehousesupply.domain.repository.WarehouseRepository;
import de.fhdo.bottledrop.warehousesupply.domain.repository.WarehouseStockItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseService {

    @Autowired private WarehouseRepository warehouseRepository;
    @Autowired private WarehouseStockItemRepository warehouseStockItemRepository;
    @Autowired private RefillRequestRepository refillRequestRepository;
    @Autowired private SupplyDispatchRepository supplyDispatchRepository;
    @Autowired private EmptiesTransferRepository emptiesTransferRepository;

    @Transactional
    public Warehouse createWarehouse(String name, String location) {
        Warehouse warehouse = new Warehouse(name, location);
        return warehouseRepository.save(warehouse);
    }

    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }

    @Transactional
    public WarehouseStockItem addStock(@NonNull String warehouseId, @NonNull String beverageTypeId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must be zero or greater");
        }

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));

        WarehouseStockItem stockItem = warehouseStockItemRepository
                .findByWarehouse_IdAndBeverageTypeId(warehouseId, beverageTypeId)
                .orElseGet(() -> {
                    WarehouseStockItem item = new WarehouseStockItem(beverageTypeId, 0);
                    warehouse.addStockItem(item);
                    return item;
                });

        stockItem.increaseQuantity(quantity);
        warehouseRepository.save(warehouse);
        return warehouseStockItemRepository.save(stockItem);
    }

    @Transactional
    public EmptiesTransfer recordEmptiesTransfer(@NonNull String warehouseId, @NonNull String sourceBottleDropPointId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must be zero or greater");
        }

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));

        if (warehouse.getEmptyBottleStock() + quantity > warehouse.getEmptyBottleCapacity()) {
            throw new IllegalStateException("Empty bottle capacity exceeded");
        }

        warehouse.increaseEmptyBottleStock(quantity);
        EmptiesTransfer transfer = new EmptiesTransfer(sourceBottleDropPointId, quantity);
        warehouse.addEmptiesTransfer(transfer);

        warehouseRepository.save(warehouse);
        return emptiesTransferRepository.save(transfer);
    }

    @Transactional
    public RefillRequest createRefillRequest(@NonNull String warehouseId, @NonNull String barId, @NonNull String beverageTypeId, int requestedQuantity) {
        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException("Requested quantity must be greater than zero");
        }

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));

        RefillRequest request = new RefillRequest(barId, beverageTypeId, requestedQuantity);
        warehouse.addRefillRequest(request);
        warehouseRepository.save(warehouse);
        return refillRequestRepository.save(request);
    }

    @Transactional
    public RefillRequest processRefillRequest(@NonNull String warehouseId, @NonNull String requestId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));

        RefillRequest request = refillRequestRepository.findByWarehouse_IdAndId(warehouseId, requestId)
                .orElseThrow(() -> new IllegalArgumentException("Refill request not found"));

        WarehouseStockItem stockItem = warehouseStockItemRepository
            .findByWarehouse_IdAndBeverageTypeId(warehouseId, request.getBeverageTypeId())
                .orElseThrow(() -> new IllegalArgumentException("No warehouse stock for beverage type"));

        int fulfilledQuantity = Math.min(stockItem.getQuantity(), request.getRequestedQuantity());
        if (fulfilledQuantity <= 0) {
            request.reject();
            return refillRequestRepository.save(request);
        }

        stockItem.decreaseQuantity(fulfilledQuantity);
        request.approve(fulfilledQuantity);

        SupplyDispatch dispatch = new SupplyDispatch(request.getBarId(), request.getBeverageTypeId(), fulfilledQuantity);
        dispatch.setRefillRequestId(request.getId());
        dispatch.setStatus(SupplyDispatch.Status.SENT);
        warehouse.addSupplyDispatch(dispatch);

        warehouseRepository.save(warehouse);
        warehouseStockItemRepository.save(stockItem);
        supplyDispatchRepository.save(dispatch);
        return refillRequestRepository.save(request);
    }

    public List<RefillRequest> getAllRefillRequests() {
        return refillRequestRepository.findAll();
    }
}