package de.fhdo.bottledrop.useraccess.application.service;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.User;
import de.fhdo.bottledrop.useraccess.domain.repository.UserRepository;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.AuthenticationResult;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.Email;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AuthenticationResult authenticate(String email, String rawPassword) {
        String normalizedEmail = Email.of(email).value();

        return userRepository.findByEmail(normalizedEmail)
                .map(user -> authenticateExistingUser(user, rawPassword))
                .orElseGet(() -> AuthenticationResult.failed("Invalid email or password."));
    }

    private AuthenticationResult authenticateExistingUser(User user, String rawPassword) {
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            return AuthenticationResult.failed("User account is not active.");
        }

        if (!user.passwordMatches(rawPassword)) {
            return AuthenticationResult.failed("Invalid email or password.");
        }

        return AuthenticationResult.success(
                user.getUserId().value(),
                user.getEmail().value(),
                user.getRole(),
                user.getAccountStatus()
        );
    }
}