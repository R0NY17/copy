package de.fhdo.bottledrop.useraccess.application.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InternalAdminAuthorizationService {

    private final String internalAdminKey;

    public InternalAdminAuthorizationService(
            @Value("${user-access.internal-admin-key:dev-internal-admin-key}") String internalAdminKey
    ) {
        this.internalAdminKey = internalAdminKey;
    }

    public void requireInternalAdmin(String providedKey) {
        if (providedKey == null || providedKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Internal admin access required."
            );
        }

        if (!internalAdminKey.equals(providedKey)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid internal admin key."
            );
        }
    }
}