package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "seller", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @Column(name = "name", length = 30)
   private String name;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "address_uuid", referencedColumnName = "uuid")
   private AddressEntity address;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "salesPerson_uuid", referencedColumnName = "uuid")
   private SalesPersonEntity salesPerson;

   @Column(name = "companyName", length = 30)
   private String companyName;

   @Column(name = "depot_id")
   private Integer depotId;

   @Column(name = "depositPercent")
   private Integer depositPercent;

   @Column(name = "depositMinimumAmount")
   private Integer depositMinimumAmount;
}
