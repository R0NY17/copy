package de.fhdo.bottledrop.barsales.domain.repository;
import de.fhdo.bottledrop.barsales.domain.model.Bar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface BarRepository extends JpaRepository<Bar, String> {}
