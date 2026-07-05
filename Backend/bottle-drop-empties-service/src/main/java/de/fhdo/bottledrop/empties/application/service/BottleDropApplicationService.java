package de.fhdo.bottledrop.empties.application.service;

import de.fhdo.bottledrop.empties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.empties.application.dto.ScanBottleRequest;
import de.fhdo.bottledrop.empties.application.dto.StartBottleDropRequest;
import de.fhdo.bottledrop.empties.domain.model.BottleDropTransaction;
import de.fhdo.bottledrop.empties.domain.model.DropPoint;
import de.fhdo.bottledrop.empties.domain.model.EmptyBottle;
import de.fhdo.bottledrop.empties.domain.repository.BottleDropRepository;
import de.fhdo.bottledrop.empties.domain.repository.DropPointRepository;
import de.fhdo.bottledrop.empties.domain.valueobject.BottleType;
import de.fhdo.bottledrop.empties.domain.valueobject.Capacity;
import de.fhdo.bottledrop.empties.infrastructure.client.WarehouseClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BottleDropApplicationService {

    private final BottleDropRepository repository;
    private final DropPointRepository dropPointRepository;
    private final WarehouseClient warehouseClient;

    public BottleDropApplicationService(
            BottleDropRepository repository,
            DropPointRepository dropPointRepository,
            WarehouseClient warehouseClient
    ) {
        this.repository = repository;
        this.dropPointRepository = dropPointRepository;
        this.warehouseClient = warehouseClient;
    }

    public BottleDropResponse startTransaction(StartBottleDropRequest request) {

        DropPoint dropPoint = dropPointRepository.findById(request.dropPointId())
                .orElseGet(() -> dropPointRepository.save(
                        new DropPoint(
                                request.dropPointId(),
                                request.dropPointName(),
                                request.address(),
                                new Capacity(request.capacity(), 0)
                        )
                ));

        BottleDropTransaction transaction =
                new BottleDropTransaction(
                        UUID.randomUUID().toString(),
                        dropPoint
                );

        repository.save(transaction);

        return BottleDropMapper.toResponse(transaction);
    }

    public BottleDropResponse scanBottle(
            String transactionId,
            ScanBottleRequest request
    ) {

        BottleDropTransaction transaction =
                repository.findById(transactionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Transaction not found"));

        EmptyBottle bottle =
                new EmptyBottle(
                        UUID.randomUUID().toString(),
                        request.barcode(),
                        new BottleType(
                                request.bottleType(),
                                request.refundValue()
                        )
                );

        transaction.addBottle(bottle);

        dropPointRepository.save(transaction.getDropPoint());
        repository.save(transaction);

        return BottleDropMapper.toResponse(transaction);
    }

    public BottleDropResponse completeTransaction(String transactionId) {

        BottleDropTransaction transaction =
                repository.findById(transactionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Transaction not found"));

        transaction.completeTransaction();

        repository.save(transaction);

        return BottleDropMapper.toResponse(transaction);
    }

    public BottleDropResponse requestTransfer(String transactionId) {

        BottleDropTransaction transaction =
                repository.findById(transactionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Transaction not found"));

        boolean transferSent = warehouseClient.sendEmptiesTransfer(
                transaction.getDropPoint().getDropPointId(),
                transaction.getBottles().size()
        );

        if (!transferSent) {
            throw new IllegalStateException("Unable to notify Warehouse service.");
        }

        transaction.requestTransfer(UUID.randomUUID().toString());

        repository.save(transaction);

        return BottleDropMapper.toResponse(transaction);
    }

    public List<BottleDropTransaction> findAll() {
        return repository.findAll();
    }

    public BottleDropTransaction findById(String id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found"));
    }

    public void decreaseDropPointLoad(String dropPointId, int amount) {
        DropPoint dropPoint = dropPointRepository.findById(dropPointId)
                .orElseThrow(() -> new IllegalArgumentException("Drop point not found"));
        dropPoint.decreaseLoad(amount);
        dropPointRepository.save(dropPoint);
    }
}