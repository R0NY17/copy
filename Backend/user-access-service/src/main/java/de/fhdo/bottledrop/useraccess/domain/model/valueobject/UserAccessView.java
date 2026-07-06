package de.fhdo.bottledrop.useraccess.domain.model.valueobject;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.User;

import java.time.LocalDateTime;

public record UserAccessView(
        String userId,
        String fullName,
        String email,
        String phone,
        Role role,
        AccountStatus accountStatus,
        LocalDateTime createdAt
) {

    public static UserAccessView from(User user) {
        return new UserAccessView(
                user.getUserId().value(),
                user.getFullName(),
                user.getEmail().value(),
                user.getPhone(),
                user.getRole(),
                user.getAccountStatus(),
                user.getCreatedAt()
        );
    }
}