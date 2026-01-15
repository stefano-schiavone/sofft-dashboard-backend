package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "port", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PortEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @Column(name = "country_code", length = 10)
   private String countryCode;

   @Column(name = "city", length = 50)
   private String city;

   @Column(name = "street", length = 70)
   private String street;

   @Column(name = "zip_code", length = 10)
   private String zipCode;
}
