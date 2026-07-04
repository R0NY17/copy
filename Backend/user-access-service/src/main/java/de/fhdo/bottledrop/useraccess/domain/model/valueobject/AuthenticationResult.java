package de.fhdo.bottledrop.useraccess.domain.model.valueobject;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;

public record AuthenticationResult(
        boolean authenticated,
        String userId,
        String email,
        Role role,
        AccountStatus accountStatus,
        String message
) {

    public static AuthenticationResult success(
            String userId,
            String email,
            Role role,
            AccountStatus accountStatus
    ) {
        return new AuthenticationResult(
                true,
                userId,
                email,
                role,
                accountStatus,
                "Authentication successful."
        );
    }

    public static AuthenticationResult failed(String message) {
        return new AuthenticationResult(
                false,
                null,
                null,
                null,
                null,
                message
        );
    }
}