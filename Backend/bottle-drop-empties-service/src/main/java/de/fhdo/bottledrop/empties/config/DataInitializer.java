package de.fhdo.bottledrop.empties.config;

import de.fhdo.bottledrop.empties.domain.model.BottleDropTransaction;
import de.fhdo.bottledrop.empties.domain.model.DropPoint;
import de.fhdo.bottledrop.empties.domain.repository.BottleDropRepository;
import de.fhdo.bottledrop.empties.domain.repository.DropPointRepository;
import de.fhdo.bottledrop.empties.domain.valueobject.Capacity;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private final BottleDropRepository transactionRepository;
    private final DropPointRepository dropPointRepository;

    public DataInitializer(
            BottleDropRepository transactionRepository,
            DropPointRepository dropPointRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.dropPointRepository = dropPointRepository;
    }

    @Override
    public void run(String... args) {

        if (!dropPointRepository.findAll().isEmpty()) {
            return;
        }

        DropPoint dp1 = dropPointRepository.save(
                new DropPoint(
                        "DP-01",
                        "Main Entrance Drop Point",
                        "Main Entrance",
                        new Capacity(100, 0)
                )
        );

        DropPoint dp2 = dropPointRepository.save(
                new DropPoint(
                        "DP-02",
                        "Food Court Drop Point",
                        "Food Court",
                        new Capacity(150, 20)
                )
        );

        DropPoint dp3 = dropPointRepository.save(
                new DropPoint(
                        "DP-03",
                        "East Gate Drop Point",
                        "East Gate",
                        new Capacity(80, 10)
                )
        );

        transactionRepository.save(
                new BottleDropTransaction(
                        UUID.randomUUID().toString(),
                        dp1
                )
        );

        transactionRepository.save(
                new BottleDropTransaction(
                        UUID.randomUUID().toString(),
                        dp2
                )
        );

        transactionRepository.save(
                new BottleDropTransaction(
                        UUID.randomUUID().toString(),
                        dp3
                )
        );
    }
}