package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "price_breakdown", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PriceBreakdownEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @Column(name = "items_total", precision = 18, scale = 2)
   private BigDecimal itemsTotal;

   @Column(name = "discount", precision = 18, scale = 2)
   private BigDecimal discount;

   @Column(name = "tax", precision = 18, scale = 2)
   private BigDecimal tax;
}
