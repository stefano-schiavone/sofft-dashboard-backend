package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "sales_offer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesOffer {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "ticketId")
  private Integer ticketId;

  @Column(name = "referenceId", length = 30)
  private String referenceId;

  @Column(name = "status")
  private Integer status;

  @Column(name = "expiresAt")
  private LocalDateTime expiresAt;

  @Column(name = "currency", length = 10)
  private String currency;

  @Column(name = "exchangeRate", precision = 18, scale = 6)
  private BigDecimal exchangeRate;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "discount_uuid", referencedColumnName = "uuid")
  private Discount discount;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customerCompany_uuid", referencedColumnName = "uuid")
  private CustomerCompany customerCompany;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "salesOfferLines_uuid", referencedColumnName = "uuid")
  private SalesOfferLine salesOfferLines;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "salesPerson_uuid", referencedColumnName = "uuid")
  private Person salesPerson;

  @Column(name = "createdAt")
  private LocalDateTime createdAt;

  @Column(name = "updatedAt")
  private LocalDateTime updatedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "totalPriceExcludingVat_uuid", referencedColumnName = "uuid")
  private Price totalPriceExcludingVat;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "priceBreakdown_uuid", referencedColumnName = "uuid")
  private PriceBreakdown priceBreakdown;
}
