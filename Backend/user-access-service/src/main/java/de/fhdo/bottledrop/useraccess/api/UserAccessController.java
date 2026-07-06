package de.fhdo.bottledrop.useraccess.api;

import de.fhdo.bottledrop.useraccess.api.dto.AccessDecisionResponse;
import de.fhdo.bottledrop.useraccess.api.dto.AccessValidationRequest;
import de.fhdo.bottledrop.useraccess.api.dto.AuthenticationResponse;
import de.fhdo.bottledrop.useraccess.api.dto.LoginRequest;
import de.fhdo.bottledrop.useraccess.api.dto.RegisterUserRequest;
import de.fhdo.bottledrop.useraccess.api.dto.UserResponse;
import de.fhdo.bottledrop.useraccess.application.service.AccessValidationService;
import de.fhdo.bottledrop.useraccess.application.service.AuthenticationService;
import de.fhdo.bottledrop.useraccess.application.service.RegistrationService;
import de.fhdo.bottledrop.useraccess.application.service.UserAccessQueryService;
import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/user-access")
public class UserAccessController {

    private static final String ACTOR_USER_ID_HEADER = "X-Actor-User-Id";

    private final RegistrationService registrationService;
    private final AuthenticationService authenticationService;
    private final AccessValidationService accessValidationService;
    private final UserAccessQueryService userAccessQueryService;

    public UserAccessController(
            RegistrationService registrationService,
            AuthenticationService authenticationService,
            AccessValidationService accessValidationService,
            UserAccessQueryService userAccessQueryService
    ) {
        this.registrationService = registrationService;
        this.authenticationService = authenticationService;
        this.accessValidationService = accessValidationService;
        this.userAccessQueryService = userAccessQueryService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> registerUser(@RequestBody RegisterUserRequest request) {
        UserResponse response = UserResponse.from(
                registrationService.registerUser(
                        request.fullName(),
                        request.email(),
                        request.password(),
                        request.phone(),
                        request.visitor(),
                        request.requestedRole(),
                        request.registrationCode()
                )
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody LoginRequest request) {
        AuthenticationResponse response = AuthenticationResponse.from(
                authenticationService.authenticate(
                        request.email(),
                        request.password()
                )
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/access/validate")
    public ResponseEntity<AccessDecisionResponse> validateAccess(
            @RequestBody AccessValidationRequest request
    ) {
        AccessDecisionResponse response = AccessDecisionResponse.from(
                accessValidationService.validateAccess(
                        request.userId(),
                        request.requiredRole()
                )
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<UserResponse> getUserAccessView(
            @PathVariable String userId,
            @RequestHeader(value = ACTOR_USER_ID_HEADER, required = false) String actorUserId
    ) {
        assertAdminUser(actorUserId);

        UserResponse response = UserResponse.from(
                userAccessQueryService.getUserAccessView(userId)
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}/role")
    public ResponseEntity<Role> getUserRole(@PathVariable String userId) {
        return ResponseEntity.ok(
                userAccessQueryService.getUserRole(userId)
        );
    }

    @GetMapping("/users/{userId}/status")
    public ResponseEntity<AccountStatus> getUserStatus(@PathVariable String userId) {
        return ResponseEntity.ok(
                userAccessQueryService.getUserStatus(userId)
        );
    }

    private void assertAdminUser(String actorUserId) {
        if (actorUserId == null || actorUserId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin login is required to access this User Access Service endpoint."
            );
        }

        Role actorRole;

        try {
            actorRole = userAccessQueryService.getUserRole(actorUserId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin user could not be verified."
            );
        }

        if (actorRole != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin users can access this User Access Service endpoint."
            );
        }
    }
}