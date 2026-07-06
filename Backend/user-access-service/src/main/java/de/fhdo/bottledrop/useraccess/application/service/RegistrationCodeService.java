package de.fhdo.bottledrop.useraccess.application.service;

import de.fhdo.bottledrop.useraccess.domain.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RegistrationCodeService {

    private final String adminCode;
    private final String plannerCode;
    private final String bartenderCode;
    private final String warehouseStaffCode;

    public RegistrationCodeService(
            @Value("${user-access.registration-code.admin:ADMIN2026}") String adminCode,
            @Value("${user-access.registration-code.planner:PLANNER2026}") String plannerCode,
            @Value("${user-access.registration-code.bartender:BAR2026}") String bartenderCode,
            @Value("${user-access.registration-code.warehouse:WAREHOUSE2026}") String warehouseStaffCode
    ) {
        this.adminCode = adminCode;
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
            throw new IllegalArgumentException("Requested role is required for staff registration.");
        }

        if (requestedRole == Role.VISITOR) {
            throw new IllegalArgumentException("Visitors do not need a staff access code. Please register as a visitor.");
        }

        if (registrationCode == null || registrationCode.isBlank()) {
            throw new IllegalArgumentException("Registration code is required for staff roles.");
        }

        String normalizedCode = registrationCode.trim();

        return switch (requestedRole) {
            case ADMIN -> validateCode(Role.ADMIN, normalizedCode, adminCode);
            case PLANNER -> validateCode(Role.PLANNER, normalizedCode, plannerCode);
            case BARTENDER -> validateCode(Role.BARTENDER, normalizedCode, bartenderCode);
            case WAREHOUSE_STAFF -> validateCode(Role.WAREHOUSE_STAFF, normalizedCode, warehouseStaffCode);
            case VISITOR -> throw new IllegalArgumentException("Visitor role is not valid for staff registration.");
            default -> throw new IllegalArgumentException("Unsupported role for staff registration: " + requestedRole);
        };
    }

    private Role validateCode(Role role, String providedCode, String expectedCode) {
        if (!expectedCode.equals(providedCode)) {
            throw new IllegalArgumentException("Invalid registration code for role " + role + ".");
        }

        return role;
    }
}