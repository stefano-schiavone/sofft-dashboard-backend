package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "depot")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Depot {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "salesOffer_uuid", referencedColumnName = "uuid")
  private SalesOffer salesOffer;

  @Column(name = "depotId")
  private Integer depotId;

  @Column(name = "name", length = 100)
  private String name;

  @Column(name = "companyName", length = 100)
  private String companyName;
}
