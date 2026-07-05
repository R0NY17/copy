package de.fhdo.bottledrop.empties.infrastructure.persistence;

import de.fhdo.bottledrop.empties.domain.model.DropPoint;
import de.fhdo.bottledrop.empties.domain.repository.DropPointRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DropPointJpaRepository
        extends JpaRepository<DropPoint, String>, DropPointRepository {
}