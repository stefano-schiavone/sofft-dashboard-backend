package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "sales_offer_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesOfferOrder {

  @Id
  @Setter(AccessLevel.NONE)
  @Column(name = "orderId", nullable = false, unique = true, updatable = false)
  private String orderId = UUID.randomUUID().toString();

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "salesOffer_uuid", referencedColumnName = "uuid", nullable = false)
  private SalesOffer salesOffer;

  @Column(name = "createdAt")
  private LocalDateTime createdAt;
}
