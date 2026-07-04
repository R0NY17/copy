package de.fhdo.bottledrop.useraccess.api.dto;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.AuthenticationResult;

public record AuthenticationResponse(
        boolean authenticated,
        String userId,
        String email,
        Role role,
        AccountStatus accountStatus,
        String message
) {

    public static AuthenticationResponse from(AuthenticationResult result) {
        return new AuthenticationResponse(
                result.authenticated(),
                result.userId(),
                result.email(),
                result.role(),
                result.accountStatus(),
                result.message()
        );
    }
}