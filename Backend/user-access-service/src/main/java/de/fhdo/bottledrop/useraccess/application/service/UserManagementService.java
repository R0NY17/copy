package de.fhdo.bottledrop.useraccess.application.service;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.User;
import de.fhdo.bottledrop.useraccess.domain.repository.UserRepository;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.UserAccessView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService {

    private final UserRepository userRepository;

    public UserManagementService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserAccessView changeRole(String userId, Role newRole) {
        User user = findUserById(userId);
        user.changeRole(newRole);

        User savedUser = userRepository.save(user);
        return UserAccessView.from(savedUser);
    }

    @Transactional
    public UserAccessView changeStatus(String userId, AccountStatus newStatus) {
        User user = findUserById(userId);

        if (newStatus == AccountStatus.ACTIVE) {
            user.activate();
        } else if (newStatus == AccountStatus.INACTIVE) {
            user.deactivate();
        } else if (newStatus == AccountStatus.BLOCKED) {
            user.block();
        } else {
            throw new IllegalArgumentException("Unsupported account status.");
        }

        User savedUser = userRepository.save(user);
        return UserAccessView.from(savedUser);
    }

    private User findUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }
}