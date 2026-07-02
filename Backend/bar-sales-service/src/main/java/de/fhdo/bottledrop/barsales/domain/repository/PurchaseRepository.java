package de.fhdo.bottledrop.barsales.domain.repository;
import de.fhdo.bottledrop.barsales.domain.model.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, String> {
}
