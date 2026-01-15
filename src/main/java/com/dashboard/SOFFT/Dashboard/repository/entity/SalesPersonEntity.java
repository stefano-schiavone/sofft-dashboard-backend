package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sales_person", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesPersonEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid;

   @Column(name = "name", length = 50)
   private String name;

   @Column(name = "email", length = 100)
   private String email;

   @Column(name = "phone_number", length = 20)
   private String phoneNumber;

   @Column(name = "type")
   private Integer type;

   @Column(name = "id")
   private Integer id;
}
