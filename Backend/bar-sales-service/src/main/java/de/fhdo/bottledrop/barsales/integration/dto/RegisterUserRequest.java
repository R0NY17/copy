package de.fhdo.bottledrop.barsales.integration.dto;

public record RegisterUserRequest(
        String fullName,
        String email,
        String password,
        Boolean visitor,
        String requestedRole,
        String registrationCode
) {
}
