package com.dashboard.SOFFT.Dashboard.model;

import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PriceBreakdown {

   private String uuid;

   private BigDecimal itemsTotal;

   private BigDecimal discount;

   private BigDecimal tax;
}
