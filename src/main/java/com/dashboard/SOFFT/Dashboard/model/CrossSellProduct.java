package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CrossSellProduct {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private Price originalPrice;

  private Price price;

  private String label;

  private String type; // document/service/product/other

  private SalesOfferLine salesOfferLine;
}
