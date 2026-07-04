package de.fhdo.bottledrop.useraccess.api.dto;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.AccessDecision;

public record AccessDecisionResponse(
        boolean allowed,
        String userId,
        Role requiredRole,
        Role actualRole,
        AccountStatus accountStatus,
        String reason
) {

    public static AccessDecisionResponse from(AccessDecision decision) {
        return new AccessDecisionResponse(
                decision.allowed(),
                decision.userId(),
                decision.requiredRole(),
                decision.actualRole(),
                decision.accountStatus(),
                decision.reason()
        );
    }
}
