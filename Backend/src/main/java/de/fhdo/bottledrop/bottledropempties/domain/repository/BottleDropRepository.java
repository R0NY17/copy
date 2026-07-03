package de.fhdo.bottledrop.bottledropempties.domain.repository;

import de.fhdo.bottledrop.bottledropempties.domain.model.BottleDropTransaction;
import de.fhdo.bottledrop.bottledropempties.domain.model.DropStatus;

import java.util.List;
import java.util.Optional;

public interface BottleDropRepository {

    BottleDropTransaction save(BottleDropTransaction transaction);

    Optional<BottleDropTransaction> findById(String id);

    List<BottleDropTransaction> findByStatus(DropStatus status);

    List<BottleDropTransaction> findByDropPointDropPointId(String dropPointId);

    List<BottleDropTransaction> findAll();
}