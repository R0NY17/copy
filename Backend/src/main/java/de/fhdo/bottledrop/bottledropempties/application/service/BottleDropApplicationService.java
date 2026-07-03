package de.fhdo.bottledrop.bottledropempties.application.service;

import de.fhdo.bottledrop.bottledropempties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.bottledropempties.application.dto.ScanBottleRequest;
import de.fhdo.bottledrop.bottledropempties.application.dto.StartBottleDropRequest;
import de.fhdo.bottledrop.bottledropempties.domain.model.*;
import de.fhdo.bottledrop.bottledropempties.domain.repository.BottleDropRepository;
import de.fhdo.bottledrop.bottledropempties.domain.valueobject.*;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BottleDropApplicationService {

    private final BottleDropRepository repository;

    public BottleDropApplicationService(BottleDropRepository repository) {
        this.repository = repository;
    }

    public BottleDropResponse startTransaction(StartBottleDropRequest request) {

        DropPoint dropPoint = new DropPoint(
                request.dropPointId(),
                request.dropPointName(),
                new GeoLocation(
                        request.latitude(),
                        request.longitude(),
                        request.address()
                ),
                new Capacity(request.capacity(), 0)
        );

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
}