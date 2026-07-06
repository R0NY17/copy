package de.fhdo.bottledrop.useraccess.api.dto;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import de.fhdo.bottledrop.useraccess.domain.model.valueobject.UserAccessView;

import java.time.LocalDateTime;

public record UserResponse(
        String userId,
        String fullName,
        String email,
        String phone,
        Role role,
        AccountStatus accountStatus,
        LocalDateTime createdAt
) {

    public static UserResponse from(UserAccessView view) {
        return new UserResponse(
                view.userId(),
                view.fullName(),
                view.email(),
                view.phone(),
                view.role(),
                view.accountStatus(),
                view.createdAt()
        );
    }
}