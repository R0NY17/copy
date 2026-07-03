package de.fhdo.bottledrop.empties.infrastructure.persistence;

import de.fhdo.bottledrop.empties.domain.model.BottleDropTransaction;
import de.fhdo.bottledrop.empties.domain.model.DropStatus;
import de.fhdo.bottledrop.empties.domain.repository.BottleDropRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BottleDropJpaRepository
        extends JpaRepository<BottleDropTransaction, String>, BottleDropRepository {

    List<BottleDropTransaction> findByStatus(DropStatus status);

    List<BottleDropTransaction> findByDropPointDropPointId(String dropPointId);
}