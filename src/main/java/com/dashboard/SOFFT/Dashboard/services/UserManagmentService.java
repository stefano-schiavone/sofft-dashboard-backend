package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.Users;
import com.dashboard.SOFFT.Dashboard.repository.UsersRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IUserManagmentService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserManagmentService implements IUserManagmentService {
    private final UsersRepository usersRepository;

    public Users authenticate(String email, String password) {
        return usersRepository.findByEmailAndPassword(email, password).orElse(null);
    }

    public UserDetailsService userDetailsService() {
        return new UserDetailsService() {
            @Override
            public UserDetails loadUserByUsername(String username) {
                return usersRepository.findByEmail(username)
                        .orElseThrow(() -> new UsernameNotFoundException("Username not found"));
            }
        };
    }

    

}
