package de.fhdo.bottledrop.empties.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record StartBottleDropRequest(

        @NotBlank
        String dropPointId,

        @NotBlank
        String dropPointName,

        @NotBlank
        String address,

        @Positive
        int capacity

) {
}