package de.fhdo.bottledrop.useraccess.domain.service;

import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.User;
import de.fhdo.bottledrop.useraccess.domain.valueobject.Credential;
import de.fhdo.bottledrop.useraccess.domain.valueobject.Email;
import de.fhdo.bottledrop.useraccess.domain.valueobject.UserId;

public class UserFactory {

    public User createUser(String fullName, String email, String rawPassword, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null.");
        }

        return new User(
                UserId.newId(),
                fullName,
                Email.of(email),
                Credential.fromRawPassword(rawPassword),
                role
        );
    }
}