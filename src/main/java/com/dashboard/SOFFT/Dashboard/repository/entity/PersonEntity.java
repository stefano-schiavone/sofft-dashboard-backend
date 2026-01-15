package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "person", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor // Needed for JPA
@AllArgsConstructor
public class PersonEntity {

   @Id
   @Column(name = "uuid")
   private String uuid = UUID.randomUUID().toString();

   // Simplified ID
   @Column(name = "person_contact_id")
   private int personContactId;

   @Column(name = "name", nullable = false, length = 50)
   private String name;

   @Column(name = "email", length = 50)
   private String email;

   @Column(name = "phone_number")
   private int phoneNumber;
}
