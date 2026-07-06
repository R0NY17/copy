package de.fhdo.bottledrop.useraccess.application.service;

import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.User;
import de.fhdo.bottledrop.useraccess.domain.repository.UserRepository;
import de.fhdo.bottledrop.useraccess.domain.service.UserFactory;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.Email;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.UserAccessView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RegistrationCodeService registrationCodeService;
    private final UserFactory userFactory = new UserFactory();

    public RegistrationService(
            UserRepository userRepository,
            RegistrationCodeService registrationCodeService
    ) {
        this.userRepository = userRepository;
        this.registrationCodeService = registrationCodeService;
    }

    @Transactional
    public UserAccessView registerUser(
            String fullName,
            String email,
            String phone,
            String rawPassword,
            Boolean visitor,
            Role requestedRole,
            String registrationCode
    ) {
        String normalizedEmail = Email.of(email).value();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("A user with this email already exists.");
        }

        Role assignedRole = registrationCodeService.resolveRole(
                visitor,
                requestedRole,
                registrationCode
        );

        User user = userFactory.createUser(
                fullName,
                normalizedEmail,
                phone,
                rawPassword,
                assignedRole
        );

        User savedUser = userRepository.save(user);

        return UserAccessView.from(savedUser);
    }
}