package com.dashboard.SOFFT.Dashboard.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesOfferLine {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private Integer status;

  private LocalDateTime reservedUntil;

  private Product product;

  private Price productPrice;

  private Delivery delivery;

  private String note;

  private String financingType;

  private Boolean isProductSeenPhysically;

  private CrossSellProduct crossSellProducts;

  private Integer ticketId;

  private String statusDescription;

  private CustomerCompany customerCompany;

  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;

  private LocalDateTime expiresAt;

  private Price totalPriceExcludingVat;

  private PriceBreakdown priceBreakdown;

  private Integer leasingCompanyId;

  private Double vatRatePercent;

  private Boolean isDepositApplicable;

  private String agreements;

  private SalesOffer salesOffer;
}
