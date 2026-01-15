package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "cross_sell_products", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CrossSellProductEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "original_price_uuid", referencedColumnName = "uuid")
   private PriceEntity originalPrice;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "price_uuid", referencedColumnName = "uuid")
   private PriceEntity price;

   @Column(name = "label", length = 250)
   private String label;

   @Column(name = "type", length = 50)
   private String type; // document/service/product/other

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "sales_offer_line_uuid", referencedColumnName = "uuid")
   private SalesOfferLineEntity salesOfferLine;
}
