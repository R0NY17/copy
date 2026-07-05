package de.fhdo.bottledrop.useraccess.api.dto;

public record RegisterUserRequest(
        String fullName,
        String email,
        String password
) {
}