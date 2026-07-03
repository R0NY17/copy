package de.fhdo.bottledrop.bottledropempties.domain.valueobject;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class BottleType {

    private String type;
    private BigDecimal refundValue;

    protected BottleType() {
    }

    public BottleType(String type, BigDecimal refundValue) {
        this.type = type;
        this.refundValue = refundValue;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getRefundValue() {
        return refundValue;
    }
}