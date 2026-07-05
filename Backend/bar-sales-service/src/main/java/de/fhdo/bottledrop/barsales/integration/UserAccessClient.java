package de.fhdo.bottledrop.barsales.integration;

import de.fhdo.bottledrop.barsales.integration.dto.AuthenticationResponse;
import de.fhdo.bottledrop.barsales.integration.dto.LoginRequest;
import de.fhdo.bottledrop.barsales.integration.dto.RegisterUserRequest;
import de.fhdo.bottledrop.barsales.integration.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-access-service")
public interface UserAccessClient {

    @PostMapping("/api/user-access/login")
    AuthenticationResponse login(@RequestBody LoginRequest request);

    @PostMapping("/api/user-access/users")
    UserResponse registerUser(@RequestBody RegisterUserRequest request);

    @org.springframework.web.bind.annotation.GetMapping("/api/user-access/users/{userId}/role")
    String getUserRole(@org.springframework.web.bind.annotation.PathVariable("userId") String userId);

}
