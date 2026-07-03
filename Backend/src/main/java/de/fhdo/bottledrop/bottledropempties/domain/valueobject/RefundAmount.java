package de.fhdo.bottledrop.bottledropempties.domain.valueobject;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class RefundAmount {

    private BigDecimal amount;
    private String currency;

    protected RefundAmount() {
    }

    public RefundAmount(BigDecimal amount, String currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public static RefundAmount zero() {
        return new RefundAmount(BigDecimal.ZERO, "EUR");
    }

    public RefundAmount add(RefundAmount other) {
        return new RefundAmount(this.amount.add(other.amount), this.currency);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}