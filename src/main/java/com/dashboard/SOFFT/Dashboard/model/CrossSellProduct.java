package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "cross_sell_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrossSellProduct {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "originalPrice_uuid", referencedColumnName = "uuid")
  private Price originalPrice;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "price_uuid", referencedColumnName = "uuid")
  private Price price;

  @Column(name = "label", length = 250)
  private String label;

  @Column(name = "type", length = 50)
  private String type; // document/service/product/other

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "salesOfferLine_uuid", referencedColumnName = "uuid")
  private SalesOfferLine salesOfferLine;
}
