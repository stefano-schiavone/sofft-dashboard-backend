package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "delivery")
@Getter
@Setter
@NoArgsConstructor // Needed for JPA
@AllArgsConstructor
@Builder
public class Delivery {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  // Many deliveries can reference one "from" address
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "fromAddress_uuid", referencedColumnName = "uuid", nullable = false)
  private Address fromAddress;

  // Many deliveries can reference one "to" address
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "toAddress_uuid", referencedColumnName = "uuid", nullable = false)
  private Address toAddress;

  @Column(name = "incoterm", length = 10)
  private String incoterm;

  @Column(name = "destinationCountryCode", length = 10)
  private String destinationCountryCode;

  @Column(name = "transportDays")
  private Integer transportDays;

  @Column(name = "originalPrice")
  private Double originalPrice;

  @Column(name = "price")
  private Double price;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shipping_uuid", referencedColumnName = "uuid")
  private Shipping shipping;
}
