package de.fhdo.bottledrop.empties.application.dto;

import de.fhdo.bottledrop.empties.domain.model.DropPoint;

public record DropPointResponse(
        String dropPointId,
        String name,
        String address,
        int currentLoad,
        int maximumCapacity,
        int availableCapacity
) {
    public static DropPointResponse from(DropPoint dropPoint) {
        return new DropPointResponse(
                dropPoint.getDropPointId(),
                dropPoint.getName(),
                dropPoint.getAddress(),
                dropPoint.getCapacity().getCurrentLoad(),
                dropPoint.getCapacity().getMaximum(),
                dropPoint.getCapacity().available()
        );
    }
}