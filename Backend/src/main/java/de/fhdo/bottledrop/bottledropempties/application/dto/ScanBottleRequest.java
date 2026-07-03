package de.fhdo.bottledrop.bottledropempties.application.dto;

import java.math.BigDecimal;

public record ScanBottleRequest(
        String barcode,
        String bottleType,
        BigDecimal refundValue
) {
}