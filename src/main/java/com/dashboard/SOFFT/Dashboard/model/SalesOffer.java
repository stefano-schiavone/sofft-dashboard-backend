package com.dashboard.SOFFT.Dashboard.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesOffer {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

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
