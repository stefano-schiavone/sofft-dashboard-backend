package com.dashboard.SOFFT.Dashboard.model;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PriceBreakdown {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private BigDecimal itemsTotal;

  private BigDecimal discount;

  private BigDecimal tax;
}
