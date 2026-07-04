package de.fhdo.bottledrop.useraccess.domain.model.valueobject;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;

public record AccessDecision(
        boolean allowed,
        String userId,
        Role requiredRole,
        Role actualRole,
        AccountStatus accountStatus,
        String reason
) {

    public static AccessDecision granted(
            String userId,
            Role requiredRole,
            Role actualRole,
            AccountStatus accountStatus
    ) {
        return new AccessDecision(
                true,
                userId,
                requiredRole,
                actualRole,
                accountStatus,
                "Access granted."
        );
    }

    public static AccessDecision denied(
            String userId,
            Role requiredRole,
            Role actualRole,
            AccountStatus accountStatus,
            String reason
    ) {
        return new AccessDecision(
                false,
                userId,
                requiredRole,
                actualRole,
                accountStatus,
                reason
        );
    }
}