package de.fhdo.bottledrop.useraccess.api;

import de.fhdo.bottledrop.useraccess.api.dto.AccessDecisionResponse;
import de.fhdo.bottledrop.useraccess.api.dto.AccessValidationRequest;
import de.fhdo.bottledrop.useraccess.api.dto.AuthenticationResponse;
import de.fhdo.bottledrop.useraccess.api.dto.ChangeRoleRequest;
import de.fhdo.bottledrop.useraccess.api.dto.ChangeStatusRequest;
import de.fhdo.bottledrop.useraccess.api.dto.LoginRequest;
import de.fhdo.bottledrop.useraccess.api.dto.RegisterUserRequest;
import de.fhdo.bottledrop.useraccess.api.dto.UserResponse;
import de.fhdo.bottledrop.useraccess.application.service.AccessValidationService;
import de.fhdo.bottledrop.useraccess.application.service.AuthenticationService;
import de.fhdo.bottledrop.useraccess.application.service.InternalAdminAuthorizationService;
import de.fhdo.bottledrop.useraccess.application.service.RegistrationService;
import de.fhdo.bottledrop.useraccess.application.service.UserAccessQueryService;
import de.fhdo.bottledrop.useraccess.application.service.UserManagementService;
import de.fhdo.bottledrop.useraccess.domain.model.AccountStatus;
import de.fhdo.bottledrop.useraccess.domain.model.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-access")
public class UserAccessController {

    private final RegistrationService registrationService;
    private final AuthenticationService authenticationService;
    private final AccessValidationService accessValidationService;
    private final UserAccessQueryService userAccessQueryService;
    private final UserManagementService userManagementService;
    private final InternalAdminAuthorizationService internalAdminAuthorizationService;

    public UserAccessController(
            RegistrationService registrationService,
            AuthenticationService authenticationService,
            AccessValidationService accessValidationService,
            UserAccessQueryService userAccessQueryService,
            UserManagementService userManagementService,
            InternalAdminAuthorizationService internalAdminAuthorizationService
    ) {
        this.registrationService = registrationService;
        this.authenticationService = authenticationService;
        this.accessValidationService = accessValidationService;
        this.userAccessQueryService = userAccessQueryService;
        this.userManagementService = userManagementService;
        this.internalAdminAuthorizationService = internalAdminAuthorizationService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> registerUser(@RequestBody RegisterUserRequest request) {
        UserResponse response = UserResponse.from(
                registrationService.registerUser(
                        request.fullName(),
                        request.email(),
                        request.password()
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
    public ResponseEntity<UserResponse> getUserAccessView(@PathVariable String userId) {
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

    @PutMapping("/internal/users/{userId}/role")
    public ResponseEntity<UserResponse> changeUserRole(
            @PathVariable String userId,
            @RequestBody ChangeRoleRequest request,
            @RequestHeader(value = "X-Internal-Admin-Key", required = false) String internalAdminKey
    ) {
        internalAdminAuthorizationService.requireInternalAdmin(internalAdminKey);

        UserResponse response = UserResponse.from(
                userManagementService.changeRole(userId, request.role())
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/internal/users/{userId}/status")
    public ResponseEntity<UserResponse> changeUserStatus(
            @PathVariable String userId,
            @RequestBody ChangeStatusRequest request,
            @RequestHeader(value = "X-Internal-Admin-Key", required = false) String internalAdminKey
    ) {
        internalAdminAuthorizationService.requireInternalAdmin(internalAdminKey);

        UserResponse response = UserResponse.from(
                userManagementService.changeStatus(userId, request.accountStatus())
        );

        return ResponseEntity.ok(response);
    }
}