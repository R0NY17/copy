package de.fhdo.bottledrop.warehousesupply.domain.repository;

import de.fhdo.bottledrop.warehousesupply.domain.model.SupplyDispatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplyDispatchRepository extends JpaRepository<SupplyDispatch, String> {}