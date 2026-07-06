package de.fhdo.bottledrop.useraccess.api.dto;

import de.fhdo.bottledrop.useraccess.domain.model.Role;

public record RegisterUserRequest(
        String fullName,
        String email,
        String phone,
        String password,
        Boolean visitor,
        Role requestedRole,
        String registrationCode
) {
}