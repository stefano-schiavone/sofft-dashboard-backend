package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "price_breakdown")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceBreakdown {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "itemsTotal", precision = 18, scale = 2)
  private BigDecimal itemsTotal;

  @Column(name = "discount", precision = 18, scale = 2)
  private BigDecimal discount;

  @Column(name = "tax", precision = 18, scale = 2)
  private BigDecimal tax;
}
