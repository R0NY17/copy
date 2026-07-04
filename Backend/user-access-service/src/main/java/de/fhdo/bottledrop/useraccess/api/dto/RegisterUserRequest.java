package de.fhdo.bottledrop.useraccess.api.dto;

import de.fhdo.bottledrop.useraccess.domain.model.Role;

public record RegisterUserRequest(
        String fullName,
        String email,
        String password,
        Role role
) {
}