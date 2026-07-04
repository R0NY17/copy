package de.fhdo.bottledrop.useraccess.api.dto;

import de.fhdo.bottledrop.useraccess.domain.model.Role;

public record AccessValidationRequest(
        String userId,
        Role requiredRole
) {
}