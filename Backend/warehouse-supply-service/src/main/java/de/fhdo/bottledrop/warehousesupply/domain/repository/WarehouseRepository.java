package de.fhdo.bottledrop.warehousesupply.domain.repository;

import de.fhdo.bottledrop.warehousesupply.domain.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, String> {}