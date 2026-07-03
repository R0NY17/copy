package de.fhdo.bottledrop.empties.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record StartBottleDropRequest(
        @NotBlank String dropPointId,
        @NotBlank String dropPointName,
        @NotBlank String address,
        double latitude,
        double longitude,
        @Positive int capacity
) {
}