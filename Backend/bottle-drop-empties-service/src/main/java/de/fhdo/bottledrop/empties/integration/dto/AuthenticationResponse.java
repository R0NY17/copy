package de.fhdo.bottledrop.empties.integration.dto;

public record AuthenticationResponse(
        boolean authenticated,
        String userId,
        String email,
        String role,
        String accountStatus,
        String message
) {
}