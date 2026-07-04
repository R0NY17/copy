package de.fhdo.bottledrop.useraccess.api.dto;

import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;

public record ChangeStatusRequest(
        AccountStatus accountStatus
) {
}