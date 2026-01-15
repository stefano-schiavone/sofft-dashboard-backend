package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "depot", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepotEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "sales_offer_uuid", referencedColumnName = "uuid")
   private SalesOfferEntity salesOffer;

   @Column(name = "depot_id")
   private Integer depotId;

   @Column(name = "name", length = 100)
   private String name;

   @Column(name = "companyName", length = 100)
   private String companyName;
}
