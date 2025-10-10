package com.dashboard.SOFFT.Dashboard.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.dto.JwtAuthenticationResponse;
import com.dashboard.SOFFT.Dashboard.dto.LoginRequest;
import com.dashboard.SOFFT.Dashboard.dto.UserResponse;
import com.dashboard.SOFFT.Dashboard.model.Users;
import com.dashboard.SOFFT.Dashboard.repository.UsersRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UsersRepository usersRepository;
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

    public UserResponse getUser(){
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var user = (UserDetails) auth.getPrincipal();
        Users userEntity = usersRepository.findByEmail(user.getUsername()).orElseThrow(() -> new UsernameNotFoundException(null));
        
        UserResponse userResponse = UserResponse.builder().fullName(userEntity.getFullName()).email(userEntity.getEmail()).build();

        return userResponse;
    }
}
