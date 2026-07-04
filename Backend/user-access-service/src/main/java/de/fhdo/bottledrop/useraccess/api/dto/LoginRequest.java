package de.fhdo.bottledrop.useraccess.api.dto;

public record LoginRequest(
        String email,
        String password
) {
}