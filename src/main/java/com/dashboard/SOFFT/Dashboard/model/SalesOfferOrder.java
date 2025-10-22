package com.dashboard.SOFFT.Dashboard.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesOfferOrder {

  @Setter(AccessLevel.NONE)
  private String orderId = UUID.randomUUID().toString();

  private SalesOffer salesOffer;

  private LocalDateTime createdAt;
}
