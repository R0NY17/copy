package de.fhdo.bottledrop.warehousesupply.domain.repository;

import de.fhdo.bottledrop.warehousesupply.domain.model.EmptiesTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmptiesTransferRepository extends JpaRepository<EmptiesTransfer, String> {}