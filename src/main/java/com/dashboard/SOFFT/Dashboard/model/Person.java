package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "person")
@Getter
@Setter
@NoArgsConstructor // Needed for JPA
@AllArgsConstructor
@Builder
public class Person {

  @Id
  @Builder.Default
  @Column(name = "uuid")
  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  // Simplified ID
  @Column(name = "personContactId")
  private int personContactId;

  @Column(name = "name", nullable = false, length = 50)
  private String name;

  @Column(name = "email", length = 50)
  private String email;

  @Column(name = "phoneNumber")
  private int phoneNumber;
}
