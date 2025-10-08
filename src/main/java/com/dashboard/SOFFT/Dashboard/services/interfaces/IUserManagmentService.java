package com.dashboard.SOFFT.Dashboard.services.interfaces;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.dashboard.SOFFT.Dashboard.model.Users;

public interface IUserManagmentService {

    Users authenticate(String email, String password);
    UserDetailsService userDetailsService();
}
  

