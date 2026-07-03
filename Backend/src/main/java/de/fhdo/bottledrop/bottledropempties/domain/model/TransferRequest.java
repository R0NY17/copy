package de.fhdo.bottledrop.bottledropempties.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class TransferRequest {

    @Id
    private String transferRequestId;

    private LocalDateTime requestedAt;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    protected TransferRequest() {
    }

    public TransferRequest(String transferRequestId) {
        this.transferRequestId = transferRequestId;
        this.requestedAt = LocalDateTime.now();
        this.status = TransferStatus.REQUESTED;
    }

    public void markRequested() {
        this.status = TransferStatus.REQUESTED;
    }

    public void markCompleted() {
        this.status = TransferStatus.COMPLETED;
    }

    public String getTransferRequestId() {
        return transferRequestId;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public TransferStatus getStatus() {
        return status;
    }
}