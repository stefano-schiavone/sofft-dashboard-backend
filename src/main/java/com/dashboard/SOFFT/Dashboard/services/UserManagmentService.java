package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.Users;
import com.dashboard.SOFFT.Dashboard.repository.UsersRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IUserManagmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserManagmentService implements IUserManagmentService {
    private final UsersRepository usersRepository;

    public Users authenticate(String email, String password) {
        return usersRepository.findByEmailAndPassword(email, password).orElse(null);
    }
}
