package de.fhdo.bottledrop.empties.api.controller;

import de.fhdo.bottledrop.empties.integration.UserAccessClient;
import de.fhdo.bottledrop.empties.integration.dto.AuthenticationResponse;
import de.fhdo.bottledrop.empties.integration.dto.LoginRequest;
import de.fhdo.bottledrop.empties.integration.dto.RegisterUserRequest;
import de.fhdo.bottledrop.empties.integration.dto.UserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserAccessClient userAccessClient;

    public AuthController(UserAccessClient userAccessClient) {
        this.userAccessClient = userAccessClient;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody LoginRequest request) {
        AuthenticationResponse response = userAccessClient.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterUserRequest request) {
        UserResponse response = userAccessClient.registerUser(request);
        return ResponseEntity.ok(response);
    }
}