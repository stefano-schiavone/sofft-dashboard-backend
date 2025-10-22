package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface IUserManagmentService {

  User authenticate(String email, String password);

  UserDetailsService userDetailsService();
}
