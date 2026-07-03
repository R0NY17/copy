package de.fhdo.bottledrop.bottledropempties.application.dto;

public record StartBottleDropRequest(
        String dropPointId,
        String dropPointName,
        String address,
        double latitude,
        double longitude,
        int capacity
) {
}