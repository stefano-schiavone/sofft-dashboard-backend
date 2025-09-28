package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "customer_company")
@Getter
@Setter
@NoArgsConstructor // Needed for JPA
@AllArgsConstructor
@Builder
public class CustomerCompany {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "name", nullable = false, length = 60)
  private String name;

  @Column(name = "vatNumber", length = 50)
  private String vatNumber;

  // Simplified ID
  @Column(name = "companyContactId")
  private Integer companyContactId;

  // One CustomerCompany can have many Addresses
  @OneToMany(fetch = FetchType.LAZY)
  @JoinColumn(name = "addresses_uuid", nullable = false)
  private List<Address> addresses;

  // One CustomerCompany can have many Persons
  @OneToMany(fetch = FetchType.LAZY)
  @JoinColumn(name = "persons_uuid", nullable = false)
  private List<Person> persons;
}
