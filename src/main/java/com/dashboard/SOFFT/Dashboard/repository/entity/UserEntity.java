package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "users", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
   @Id
   @GeneratedValue(strategy = GenerationType.AUTO)
   private UUID id;

   @Column(name = "full_name", nullable = false)
   private String fullName;

   @Column(name = "email", nullable = false, unique = true, length = 50)
   private String email;

   @Column(name = "password", nullable = false)
   private String password;
}
