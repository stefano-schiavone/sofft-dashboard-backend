package com.dashboard.SOFFT.Dashboard;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.SecurityProperties.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.dashboard.SOFFT.Dashboard.model.Users;
import com.dashboard.SOFFT.Dashboard.repository.UsersRepository;

import lombok.AllArgsConstructor;

@SpringBootApplication
@AllArgsConstructor
public class SofftDashboardApplication implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final UsersRepository usersRepository;

    public static void main(String[] args) {
        SpringApplication.run(SofftDashboardApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Users user = new Users("Some name", "oliver.skiles@hotmail.com", "$2a$10$1Uja23b.ShW6A5Y5r98QM.ay9.rM3lC6wylO2Cev71IJRaZna8FKC");
        // usersRepository.save(user);

        String plainPassword = "*9umAt39Z$C";
        String hashedPassword = passwordEncoder.encode(plainPassword);

        System.out.println("=== Hashed Password at Startup ===");
        System.out.println("Plain: " + plainPassword);
        System.out.println("Hashed: " + hashedPassword);
    }
}
