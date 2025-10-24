package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.User;
import com.dashboard.SOFFT.Dashboard.repository.UserRepository;
import com.dashboard.SOFFT.Dashboard.repository.mapper.UserMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IUserManagmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserManagmentService implements IUserManagmentService {
  private final UserRepository userRepository;
  private final UserMapper userMapper;

  public User authenticate(String email, String password) {
    return userRepository
        .findByEmailAndPassword(email, password)
        .map(userMapper::toModel) // map once
        .orElse(null);
  }

  public UserDetailsService userDetailsService() {
    return new UserDetailsService() {
      @Override
      public UserDetails loadUserByUsername(String username) {
        return userMapper.toModel(
            userRepository
                .findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Username not found")));
      }
    };
  }
}
