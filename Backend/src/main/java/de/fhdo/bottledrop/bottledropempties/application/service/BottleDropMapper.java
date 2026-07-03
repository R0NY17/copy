package de.fhdo.bottledrop.bottledropempties.application.service;

import de.fhdo.bottledrop.bottledropempties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.bottledropempties.domain.model.BottleDropTransaction;

public final class BottleDropMapper {

    private BottleDropMapper() {
    }

    public static BottleDropResponse toResponse(BottleDropTransaction transaction) {
        return BottleDropResponse.from(transaction);
    }
}