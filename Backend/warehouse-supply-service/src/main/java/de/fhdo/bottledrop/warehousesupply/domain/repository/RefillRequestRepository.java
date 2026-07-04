package de.fhdo.bottledrop.warehousesupply.domain.repository;

import de.fhdo.bottledrop.warehousesupply.domain.model.RefillRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefillRequestRepository extends JpaRepository<RefillRequest, String> {
    Optional<RefillRequest> findByWarehouseIdAndId(String warehouseId, String id);
}