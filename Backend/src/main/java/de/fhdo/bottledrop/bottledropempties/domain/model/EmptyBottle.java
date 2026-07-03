package de.fhdo.bottledrop.bottledropempties.domain.model;

import de.fhdo.bottledrop.bottledropempties.domain.valueobject.BottleCondition;
import de.fhdo.bottledrop.bottledropempties.domain.valueobject.BottleType;
import jakarta.persistence.*;

@Entity
public class EmptyBottle {

    @Id
    private String bottleId;

    private String barcode;

    @Embedded
    private BottleType bottleType;

    @Enumerated(EnumType.STRING)
    private BottleCondition condition;

    protected EmptyBottle() {
    }

    public EmptyBottle(String bottleId, String barcode, BottleType bottleType) {
        this.bottleId = bottleId;
        this.barcode = barcode;
        this.bottleType = bottleType;
        this.condition = BottleCondition.ACCEPTED;
    }

    public boolean validate() {
        return barcode != null && !barcode.isBlank() && condition == BottleCondition.ACCEPTED;
    }

    public void markAccepted() {
        this.condition = BottleCondition.ACCEPTED;
    }

    public void markRejected() {
        this.condition = BottleCondition.REJECTED;
    }

    public String getBottleId() {
        return bottleId;
    }

    public String getBarcode() {
        return barcode;
    }

    public BottleType getBottleType() {
        return bottleType;
    }

    public BottleCondition getCondition() {
        return condition;
    }
}