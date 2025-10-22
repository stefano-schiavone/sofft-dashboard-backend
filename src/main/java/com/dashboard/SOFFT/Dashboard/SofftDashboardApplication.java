package com.dashboard.SOFFT.Dashboard;

import com.dashboard.SOFFT.Dashboard.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

<<<<<<< HEAD
import lombok.AllArgsConstructor;

=======
>>>>>>> 97751b48a3c4d77bda9b43b58151ef0b462ab2ef
@SpringBootApplication
@AllArgsConstructor
public class SofftDashboardApplication implements CommandLineRunner {

<<<<<<< HEAD
    private final PasswordEncoder passwordEncoder;
=======
  private final PasswordEncoder passwordEncoder;
  private final UserRepository usersRepository;
>>>>>>> 97751b48a3c4d77bda9b43b58151ef0b462ab2ef

  public static void main(String[] args) {
    SpringApplication.run(SofftDashboardApplication.class, args);
  }

  @Override
  public void run(String... args) throws Exception {
    // Users user = new Users("Some name", "oliver.skiles@hotmail.com",
    // "$2a$10$1Uja23b.ShW6A5Y5r98QM.ay9.rM3lC6wylO2Cev71IJRaZna8FKC");
    // usersRepository.save(user);

    String plainPassword = "*9umAt39Z$C";
    String hashedPassword = passwordEncoder.encode(plainPassword);

    System.out.println("=== Hashed Password at Startup ===");
    System.out.println("Plain: " + plainPassword);
    System.out.println("Hashed: " + hashedPassword);
  }
}
