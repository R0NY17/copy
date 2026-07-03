package de.fhdo.bottledrop.bottledropempties.domain.model;

import de.fhdo.bottledrop.bottledropempties.domain.valueobject.RefundAmount;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class BottleDropTransaction {

    @Id
    private String transactionId;

    private LocalDateTime dropDate;

    @Enumerated(EnumType.STRING)
    private DropStatus status;

    @Embedded
    private RefundAmount totalRefund;

    @ManyToOne(cascade = CascadeType.ALL)
    private DropPoint dropPoint;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmptyBottle> bottles = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL)
    private TransferRequest transferRequest;

    protected BottleDropTransaction() {
    }

    public BottleDropTransaction(String transactionId, DropPoint dropPoint) {
        this.transactionId = transactionId;
        this.dropPoint = dropPoint;
        this.dropDate = LocalDateTime.now();
        this.status = DropStatus.STARTED;
        this.totalRefund = RefundAmount.zero();
    }

    public void addBottle(EmptyBottle bottle) {
        if (status == DropStatus.COMPLETED || status == DropStatus.CANCELLED) {
            throw new IllegalStateException("Cannot add bottle to a closed transaction");
        }

        if (!dropPoint.hasAvailableCapacity()) {
            throw new IllegalStateException("Drop point has no available capacity");
        }

        if (!bottle.validate()) {
            throw new IllegalArgumentException("Bottle is not valid");
        }

        bottles.add(bottle);
        dropPoint.increaseLoad(1);
        totalRefund = totalRefund.add(
                new RefundAmount(bottle.getBottleType().getRefundValue(), "EUR")
        );
        status = DropStatus.IN_PROGRESS;
    }

    public RefundAmount calculateRefund() {
        return totalRefund;
    }

    public void completeTransaction() {
        if (bottles.isEmpty()) {
            throw new IllegalStateException("Cannot complete transaction without bottles");
        }

        this.status = DropStatus.COMPLETED;
    }

    public void cancelTransaction() {
        this.status = DropStatus.CANCELLED;
    }

    public TransferRequest requestTransfer(String transferRequestId) {
        if (transferRequest != null) {
            throw new IllegalStateException("Transfer already requested");
        }

        this.transferRequest = new TransferRequest(transferRequestId);
        return transferRequest;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getDropDate() {
        return dropDate;
    }

    public DropStatus getStatus() {
        return status;
    }

    public RefundAmount getTotalRefund() {
        return totalRefund;
    }

    public DropPoint getDropPoint() {
        return dropPoint;
    }

    public List<EmptyBottle> getBottles() {
        return bottles;
    }

    public TransferRequest getTransferRequest() {
        return transferRequest;
    }
}