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
@Builder
public class CustomerCompany {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "uuid")
  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "name", nullable = false, length = 60)
  private String name;

  @Column(name = "vatNumber", length = 50)
  private String vatNumber;

  // Simplified ID
  @Column(name = "companyContactId")
  private int companyContactId;

  // One CustomerCompany can have many Addresses
  @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Address> addresses;

  // One CustomerCompany can have many Persons
  @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Person> persons;
}
