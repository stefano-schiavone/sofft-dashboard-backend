package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "sales_offer_orders", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesOfferOrderEntity {

   @Id

   @Column(name = "order_id", nullable = false, unique = true, updatable = false)
   private String orderId = UUID.randomUUID().toString();

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "sales_offer_uuid", referencedColumnName = "uuid", nullable = false)
   private SalesOfferEntity salesOffer;

   @Column(name = "created_at")
   private LocalDateTime createdAt;
}
