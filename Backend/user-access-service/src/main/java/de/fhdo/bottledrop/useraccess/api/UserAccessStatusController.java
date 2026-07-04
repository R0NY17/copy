package de.fhdo.bottledrop.useraccess.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
public class UserAccessStatusController {

    @GetMapping("/api/user-access/status")
    public StatusResponse getStatus() {
        return new StatusResponse(
                "user-access-service",
                "running",
                LocalDateTime.now()
        );
    }

    public record StatusResponse(
            String service,
            String status,
            LocalDateTime timestamp
    ) {
    }
}