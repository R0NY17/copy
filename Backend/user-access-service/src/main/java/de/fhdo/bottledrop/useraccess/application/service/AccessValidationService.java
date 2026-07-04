package de.fhdo.bottledrop.useraccess.application.service;

import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.repository.UserRepository;
import de.fhdo.bottledrop.useraccess.domain.service.AccessRuleSpec;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.AccessDecision;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessValidationService {

    private final UserRepository userRepository;
    private final AccessRuleSpec accessRuleSpec = new AccessRuleSpec();

    public AccessValidationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AccessDecision validateAccess(String userId, Role requiredRole) {
        return userRepository.findById(userId)
                .map(user -> accessRuleSpec.evaluate(user, requiredRole))
                .orElseGet(() -> AccessDecision.denied(
                        userId,
                        requiredRole,
                        null,
                        null,
                        "User not found."
                ));
    }
}