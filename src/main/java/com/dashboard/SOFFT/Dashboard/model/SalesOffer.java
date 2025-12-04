package com.dashboard.SOFFT.Dashboard.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesOffer {

   private String uuid;

   private Integer ticketId;

   private String referenceId;

   private Integer status;

   private LocalDateTime expiresAt;

   private String currency;

   private BigDecimal exchangeRate;

   private Discount discount;

   private CustomerCompany customerCompany;

   private List<SalesOfferLine> salesOfferLines;

   private SalesPerson salesPerson;

   private LocalDateTime createdAt;

   private LocalDateTime updatedAt;

   private Price totalPriceExcludingVat;

   private PriceBreakdown priceBreakdown;
}
