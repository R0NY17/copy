package de.fhdo.bottledrop.empties.config;

import de.fhdo.bottledrop.empties.domain.model.BottleDropTransaction;
import de.fhdo.bottledrop.empties.domain.model.DropPoint;
import de.fhdo.bottledrop.empties.domain.repository.BottleDropRepository;
import de.fhdo.bottledrop.empties.domain.valueobject.Capacity;
import de.fhdo.bottledrop.empties.domain.valueobject.GeoLocation;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private final BottleDropRepository repository;

    public DataInitializer(BottleDropRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }

        createSampleTransaction(
                "DP-01",
                "Main Entrance Drop Point",
                "Main Entrance",
                51.5136,
                7.4653,
                100,
                0
        );

        createSampleTransaction(
                "DP-02",
                "Food Court Drop Point",
                "Food Court",
                51.5140,
                7.4661,
                150,
                20
        );

        createSampleTransaction(
                "DP-03",
                "East Gate Drop Point",
                "East Gate",
                51.5128,
                7.4644,
                80,
                10
        );
    }

    private void createSampleTransaction(
            String dropPointId,
            String name,
            String address,
            double latitude,
            double longitude,
            int capacity,
            int currentLoad
    ) {
        DropPoint dropPoint = new DropPoint(
                dropPointId,
                name,
                new GeoLocation(latitude, longitude, address),
                new Capacity(capacity, currentLoad)
        );

        BottleDropTransaction transaction = new BottleDropTransaction(
                UUID.randomUUID().toString(),
                dropPoint
        );

        repository.save(transaction);
    }
}