package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "customer_company", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCompanyEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @Column(name = "name", nullable = false, length = 60)
   private String name;

   @Column(name = "vat_number", length = 50)
   private String vatNumber;

   @Column(name = "company_contact_id")
   private Integer companyContactId;

   // One CustomerCompany can have many Addresses
   @OneToMany(mappedBy = "customerCompany", fetch = FetchType.LAZY)
   private List<AddressEntity> addresses = new ArrayList<>();

   // FIXED: One CustomerCompany can have many Persons
   @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
   @JoinColumn(name = "company_uuid") // This column will be added to person table
   private List<PersonEntity> persons = new ArrayList<>();
}
