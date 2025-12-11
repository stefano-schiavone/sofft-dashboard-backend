package com.dashboard.SOFFT.Dashboard;

import com.dashboard.SOFFT.Dashboard.dto.JwtAuthenticationResponse;
import com.dashboard.SOFFT.Dashboard.dto.LoginRequest;
import com.dashboard.SOFFT.Dashboard.dto.UserResponse;
import com.dashboard.SOFFT.Dashboard.model.User;
import com.dashboard.SOFFT.Dashboard.repository.UserRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.UserEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.UserMapper;
import com.dashboard.SOFFT.Dashboard.services.AuthenticationService;
import com.dashboard.SOFFT.Dashboard.services.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthenticationService authenticationService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLoginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@mail.com");
        request.setPassword("password");

        UserEntity userEntity = new UserEntity();
        userEntity.setEmail("test@mail.com");
        userEntity.setPassword("password");

        User userModel = new User();
        userModel.setEmail("test@mail.com");
        userModel.setPassword("password");

        when(userRepository.findByEmail("test@mail.com")).thenReturn(Optional.of(userEntity));

        when(userMapper.toModel(userEntity)).thenReturn(userModel);

        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("mocked-jwt-token");

        JwtAuthenticationResponse response = authenticationService.login(request);

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("test@mail.com", "password"));

        assertNotNull(response);
        assertEquals("mocked-jwt-token", response.getToken());
    }

    @Test
    void testGetUserSuccess() {
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername("test@mail.com")
                .password("pass")
                .authorities("USER")
                .build();

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        UserEntity userEntity = new UserEntity();
        userEntity.setEmail("test@mail.com");
        userEntity.setFullName("Test User");
        userEntity.setPassword("pass");

        when(userRepository.findByEmail("test@mail.com")).thenReturn(Optional.of(userEntity));

        User userModel = new User();
        userModel.setEmail("test@mail.com");
        userModel.setFullName("Test User");
        when(userMapper.toModel(userEntity)).thenReturn(userModel);

        UserResponse response = authenticationService.getUser();

        assertNotNull(response);
        assertEquals("Test User", response.getFullName());
        assertEquals("test@mail.com", response.getEmail());
    }

}
