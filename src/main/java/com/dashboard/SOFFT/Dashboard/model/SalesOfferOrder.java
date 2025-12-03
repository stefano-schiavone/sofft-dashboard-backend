package com.dashboard.SOFFT.Dashboard.model;

import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesOfferOrder {

   private String orderId;

   private SalesOffer salesOffer;

   private LocalDateTime createdAt;
}
