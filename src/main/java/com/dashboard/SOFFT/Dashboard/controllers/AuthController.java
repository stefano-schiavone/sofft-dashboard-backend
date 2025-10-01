package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.AuthRequest;
import com.dashboard.SOFFT.Dashboard.dto.AuthResponse;
import com.dashboard.SOFFT.Dashboard.model.Users;
import com.dashboard.SOFFT.Dashboard.services.UserManagmentService;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IUserManagmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final IUserManagmentService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        Users u = userService.authenticate(req.getEmail(), req.getPassword());
        if (u != null) {
            return ResponseEntity.ok(new AuthResponse(true, "OK", u.getId(), u.getEmail()));
        }
        return ResponseEntity.status(401).body(new AuthResponse(false, "Invalid credentials", null, null));
    }
}
