package de.fhdo.bottledrop.barsales.domain.repository;
import de.fhdo.bottledrop.barsales.domain.model.RefillRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface RefillRequestRepository extends JpaRepository<RefillRequest, String> {
    List<RefillRequest> findByBarId(String barId);
}
