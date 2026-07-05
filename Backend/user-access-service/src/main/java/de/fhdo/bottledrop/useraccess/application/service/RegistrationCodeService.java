package de.fhdo.bottledrop.useraccess.application.service;

import de.fhdo.bottledrop.useraccess.domain.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RegistrationCodeService {

    private final String plannerCode;
    private final String bartenderCode;
    private final String warehouseStaffCode;

    public RegistrationCodeService(
            @Value("${user-access.registration-code.planner:PLANNER2026}") String plannerCode,
            @Value("${user-access.registration-code.bartender:BAR2026}") String bartenderCode,
            @Value("${user-access.registration-code.warehouse:WAREHOUSE2026}") String warehouseStaffCode
    ) {
        this.plannerCode = plannerCode;
        this.bartenderCode = bartenderCode;
        this.warehouseStaffCode = warehouseStaffCode;
    }

    public Role resolveRole(Boolean visitor, Role requestedRole, String registrationCode) {
        boolean isVisitorRegistration = visitor == null || visitor;

        if (isVisitorRegistration) {
            return Role.VISITOR;
        }

        if (requestedRole == null) {
            throw new IllegalArgumentException("Requested role is required for non-visitor registration.");
        }

        if (requestedRole == Role.VISITOR) {
            return Role.VISITOR;
        }

        if (registrationCode == null || registrationCode.isBlank()) {
            throw new IllegalArgumentException("Registration code is required for privileged roles.");
        }

        String normalizedCode = registrationCode.trim();

        return switch (requestedRole) {
            case PLANNER -> validateCode(Role.PLANNER, normalizedCode, plannerCode);
            case BARTENDER -> validateCode(Role.BARTENDER, normalizedCode, bartenderCode);
            case WAREHOUSE_STAFF -> validateCode(Role.WAREHOUSE_STAFF, normalizedCode, warehouseStaffCode);
            case VISITOR -> Role.VISITOR;
        };
    }

    private Role validateCode(Role role, String providedCode, String expectedCode) {
        if (!expectedCode.equals(providedCode)) {
            throw new IllegalArgumentException("Invalid registration code for role " + role + ".");
        }

        return role;
    }
}