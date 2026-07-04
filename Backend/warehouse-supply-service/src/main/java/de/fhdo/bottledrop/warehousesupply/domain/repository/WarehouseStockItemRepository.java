package de.fhdo.bottledrop.warehousesupply.domain.repository;

import de.fhdo.bottledrop.warehousesupply.domain.model.WarehouseStockItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WarehouseStockItemRepository extends JpaRepository<WarehouseStockItem, String> {
    Optional<WarehouseStockItem> findByWarehouse_IdAndBeverageTypeId(String warehouseId, String beverageTypeId);
}