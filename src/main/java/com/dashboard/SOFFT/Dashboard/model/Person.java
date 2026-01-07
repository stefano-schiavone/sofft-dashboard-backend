package com.dashboard.SOFFT.Dashboard.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Person {

   private String uuid;

   // Simplified ID
   private int personContactId;

   private String name;

   private String email;

   private int phoneNumber;
}
