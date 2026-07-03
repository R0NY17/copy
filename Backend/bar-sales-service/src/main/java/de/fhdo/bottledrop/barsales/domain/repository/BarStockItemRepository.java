package de.fhdo.bottledrop.barsales.domain.repository;
import de.fhdo.bottledrop.barsales.domain.model.BarStockItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface BarStockItemRepository extends JpaRepository<BarStockItem, String> {
    Optional<BarStockItem> findByBarIdAndBeverageTypeId(String barId, String beverageTypeId);
}
