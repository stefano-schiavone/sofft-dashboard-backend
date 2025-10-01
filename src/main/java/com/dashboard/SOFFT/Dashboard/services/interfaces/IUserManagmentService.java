package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.model.Users;

public interface IUserManagmentService {

    Users authenticate(String email, String password);
}
  

