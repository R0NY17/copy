package de.fhdo.bottledrop.empties.domain.repository;

import de.fhdo.bottledrop.empties.domain.model.DropPoint;

import java.util.List;
import java.util.Optional;

public interface DropPointRepository {

    DropPoint save(DropPoint dropPoint);

    Optional<DropPoint> findById(String dropPointId);

    List<DropPoint> findAll();

    boolean existsById(String dropPointId);
}