package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.JwtAuthenticationResponse;
import com.dashboard.SOFFT.Dashboard.dto.LoginRequest;
import com.dashboard.SOFFT.Dashboard.services.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> login(@RequestBody LoginRequest request) {
        JwtAuthenticationResponse authResponse = authenticationService.login(request);
        return ResponseEntity.ok(authResponse);

    }
}
