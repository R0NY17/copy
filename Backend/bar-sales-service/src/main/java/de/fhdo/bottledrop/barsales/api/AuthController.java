package de.fhdo.bottledrop.barsales.api;

import de.fhdo.bottledrop.barsales.integration.UserAccessClient;
import de.fhdo.bottledrop.barsales.integration.dto.AuthenticationResponse;
import de.fhdo.bottledrop.barsales.integration.dto.LoginRequest;
import de.fhdo.bottledrop.barsales.integration.dto.RegisterUserRequest;
import de.fhdo.bottledrop.barsales.integration.dto.UserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        RegisterUserRequest visitorRequest = new RegisterUserRequest(
                request.fullName(),
                request.email(),
                request.password(),
                true,
                "VISITOR",
                request.registrationCode()
        );
        UserResponse response = userAccessClient.registerUser(visitorRequest);
        return ResponseEntity.ok(response);
    }
}
