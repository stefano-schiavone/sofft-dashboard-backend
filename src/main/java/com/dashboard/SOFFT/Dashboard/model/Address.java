package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "address")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "contactAddressId")
  @Setter(AccessLevel.NONE)
  private Integer contactAddressId;

  @Column(name = "uuid", nullable = false, length = 100, unique = true)
  private String uuid;

  @Column(name = "companyName", nullable = false, length = 50)
  private String companyName;

  @Column(name = "countryCode", length = 5)
  private String countryCode;

  @Column(name = "city", length = 50)
  private String city;

  @Column(name = "street", length = 60)
  private String street;

  @Column(name = "zipCode", length = 10)
  private String zipCode;

  @Column(name = "area", length = 10)
  private String area;

  @Column(name = "type")
  private Integer type;
}
