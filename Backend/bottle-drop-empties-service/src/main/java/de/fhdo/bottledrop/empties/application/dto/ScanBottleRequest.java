package de.fhdo.bottledrop.empties.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ScanBottleRequest(
        @NotBlank String barcode,
        @NotBlank String bottleType,
        @NotNull @Positive BigDecimal refundValue
) {
}