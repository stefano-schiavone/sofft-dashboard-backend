package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "sales_offer_line")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesOfferLine {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "status")
  private Integer status;

  @Column(name = "reservedUntil")
  private LocalDateTime reservedUntil;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_uuid", referencedColumnName = "uuid")
  private Product product;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "productPrice_uuid", referencedColumnName = "uuid")
  private Price productPrice;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "delivery_uuid", referencedColumnName = "uuid")
  private Delivery delivery;

  @Column(name = "note", columnDefinition = "TEXT")
  private String note;

  @Column(name = "financingType", length = 50)
  private String financingType;

  @Column(name = "isProductSeenPhysically")
  private Boolean isProductSeenPhysically;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "crossSellProducts_uuid", referencedColumnName = "uuid")
  private CrossSellProduct crossSellProducts;

  @Column(name = "ticketId")
  private Integer ticketId;

  @Column(name = "statusDescription", length = 20)
  private String statusDescription;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customerCompany_uuid", referencedColumnName = "uuid")
  private CustomerCompany customerCompany;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "salesPersons_uuid", referencedColumnName = "uuid")
  private Person salesPerson;

  @Column(name = "createdAt")
  private LocalDateTime createdAt;

  @Column(name = "updatedAt")
  private LocalDateTime updatedAt;

  @Column(name = "expiresAt")
  private LocalDateTime expiresAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "totalPriceExcludingVat_uuid", referencedColumnName = "uuid")
  private Price totalPriceExcludingVat;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "priceBreakdown_uuid", referencedColumnName = "uuid")
  private PriceBreakdown priceBreakdown;

  @Column(name = "leasingCompanyId")
  private Integer leasingCompanyId;

  @Column(name = "vatRatePercent")
  private Double vatRatePercent;

  @Column(name = "isDepositApplicable")
  private Boolean isDepositApplicable;

  @Column(name = "agreements", columnDefinition = "TEXT")
  private String agreements;
}
