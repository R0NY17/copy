package de.fhdo.bottledrop.useraccess.application.service;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.repository.UserRepository;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.UserAccessView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccessQueryService {

    private final UserRepository userRepository;

    public UserAccessQueryService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserAccessView getUserAccessView(String userId) {
        return userRepository.findById(userId)
                .map(UserAccessView::from)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    @Transactional(readOnly = true)
    public Role getUserRole(String userId) {
        return userRepository.findById(userId)
                .map(user -> user.getRole())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    @Transactional(readOnly = true)
    public AccountStatus getUserStatus(String userId) {
        return userRepository.findById(userId)
                .map(user -> user.getAccountStatus())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }
}