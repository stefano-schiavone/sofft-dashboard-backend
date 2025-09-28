package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "seller")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seller {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "name", length = 30)
  private String name;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "address_uuid", referencedColumnName = "uuid")
  private Address address;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "salesPerson_uuid", referencedColumnName = "uuid")
  private SalesPerson salesPerson;

  @Column(name = "companyName", length = 30)
  private String companyName;

  @Column(name = "depot_id")
  private Integer depotId;

  @Column(name = "depositPercent")
  private Integer depositPercent;

  @Column(name = "depositMinimumAmount")
  private Integer depositMinimumAmount;
}
