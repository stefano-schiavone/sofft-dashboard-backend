package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Person {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  // Simplified ID
  private int personContactId;

  private String name;

  private String email;

  private int phoneNumber;
}
