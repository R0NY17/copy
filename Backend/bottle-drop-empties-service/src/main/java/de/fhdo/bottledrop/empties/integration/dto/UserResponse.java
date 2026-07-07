package de.fhdo.bottledrop.empties.integration.dto;

public record UserResponse(
        String id,
        String fullName,
        String email,
        String role,
        String accountStatus
) {
}