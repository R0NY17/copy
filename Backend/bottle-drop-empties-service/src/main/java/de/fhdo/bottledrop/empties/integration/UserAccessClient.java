package de.fhdo.bottledrop.empties.integration;

import de.fhdo.bottledrop.empties.integration.dto.AuthenticationResponse;
import de.fhdo.bottledrop.empties.integration.dto.LoginRequest;
import de.fhdo.bottledrop.empties.integration.dto.RegisterUserRequest;
import de.fhdo.bottledrop.empties.integration.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "user-access-service")
public interface UserAccessClient {

    @PostMapping("/api/user-access/login")
    AuthenticationResponse login(@RequestBody LoginRequest request);

    @PostMapping("/api/user-access/users")
    UserResponse registerUser(@RequestBody RegisterUserRequest request);

    @GetMapping("/api/user-access/users/{userId}/role")
    String getUserRole(@PathVariable("userId") String userId);
}