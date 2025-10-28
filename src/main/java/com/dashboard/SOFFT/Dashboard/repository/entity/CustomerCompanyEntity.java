package com.dashboard.SOFFT.Dashboard.repository.entity;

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
public class CustomerCompanyEntity {

  @Id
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
  @OneToMany(mappedBy = "customerCompany", fetch = FetchType.LAZY)
  private List<AddressEntity> addresses;

  // One CustomerCompany can have many Persons
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  @JoinColumn(name = "persons_uuid", nullable = false)
  private List<PersonEntity> persons;
}
