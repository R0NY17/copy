package de.fhdo.bottledrop.useraccess.domain.service;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.User;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.AccessDecision;

public class AccessRuleSpec {

    public AccessDecision evaluate(User user, Role requiredRole) {
        if (user == null) {
            return AccessDecision.denied(
                    null,
                    requiredRole,
                    null,
                    null,
                    "User not found."
            );
        }

        if (requiredRole == null) {
            return AccessDecision.denied(
                    user.getUserId().value(),
                    null,
                    user.getRole(),
                    user.getAccountStatus(),
                    "Required role must not be null."
            );
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            return AccessDecision.denied(
                    user.getUserId().value(),
                    requiredRole,
                    user.getRole(),
                    user.getAccountStatus(),
                    "User account is not active."
            );
        }

        if (!user.hasRole(requiredRole)) {
            return AccessDecision.denied(
                    user.getUserId().value(),
                    requiredRole,
                    user.getRole(),
                    user.getAccountStatus(),
                    "User does not have the required role."
            );
        }

        return AccessDecision.granted(
                user.getUserId().value(),
                requiredRole,
                user.getRole(),
                user.getAccountStatus()
        );
    }
}