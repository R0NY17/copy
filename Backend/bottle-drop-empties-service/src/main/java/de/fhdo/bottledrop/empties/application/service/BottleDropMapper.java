package de.fhdo.bottledrop.empties.application.service;

import de.fhdo.bottledrop.empties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.empties.domain.model.BottleDropTransaction;

public final class BottleDropMapper {

    private BottleDropMapper() {
    }

    public static BottleDropResponse toResponse(BottleDropTransaction transaction) {
        return BottleDropResponse.from(transaction);
    }
}