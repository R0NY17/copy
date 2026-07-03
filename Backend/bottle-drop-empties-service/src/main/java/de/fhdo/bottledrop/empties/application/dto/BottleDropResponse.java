package de.fhdo.bottledrop.empties.application.dto;

import de.fhdo.bottledrop.empties.domain.model.BottleDropTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BottleDropResponse(
        String transactionId,
        String dropPointId,
        String dropPointName,
        String status,
        int bottleCount,
        BigDecimal totalRefund,
        String currency,
        LocalDateTime dropDate
) {
    public static BottleDropResponse from(BottleDropTransaction transaction) {
        return new BottleDropResponse(
                transaction.getTransactionId(),
                transaction.getDropPoint().getDropPointId(),
                transaction.getDropPoint().getName(),
                transaction.getStatus().name(),
                transaction.getBottles().size(),
                transaction.getTotalRefund().getAmount(),
                transaction.getTotalRefund().getCurrency(),
                transaction.getDropDate()
        );
    }
}