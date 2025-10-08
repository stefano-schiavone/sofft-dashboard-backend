package com.dashboard.SOFFT.Dashboard.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.dto.JwtAuthenticationResponse;
import com.dashboard.SOFFT.Dashboard.dto.LoginRequest;
import com.dashboard.SOFFT.Dashboard.repository.UsersRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UsersRepository usersRepository;
    // private final IUserManagmentService userManagmentService;
    // private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public JwtAuthenticationResponse login(LoginRequest request) {
        authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        UserDetails user = usersRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException());

        var jwt = jwtService.generateToken(user);
        return JwtAuthenticationResponse.builder().token(jwt).build();

    }
}
