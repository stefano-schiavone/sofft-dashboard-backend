package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "sales_offer_line", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesOfferLineEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @Column(name = "status")
   private Integer status;

   @Column(name = "reservedUntil")
   private LocalDateTime reservedUntil;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "product_uuid", referencedColumnName = "uuid")
   private ProductEntity product;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "productPrice_uuid", referencedColumnName = "uuid")
   private PriceEntity productPrice;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "delivery_uuid", referencedColumnName = "uuid")
   private DeliveryEntity delivery;

   @Column(name = "note", columnDefinition = "TEXT")
   private String note;

   @Column(name = "financingType", length = 50)
   private String financingType;

   @Column(name = "isProductSeenPhysically")
   private Boolean isProductSeenPhysically;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "crossSellProducts_uuid", referencedColumnName = "uuid")
   private CrossSellProductEntity crossSellProducts;

   @Column(name = "ticketId")
   private Integer ticketId;

   @Column(name = "statusDescription", length = 20)
   private String statusDescription;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "customerCompany_uuid", referencedColumnName = "uuid")
   private CustomerCompanyEntity customerCompany;

   @Column(name = "createdAt")
   private LocalDateTime createdAt;

   @Column(name = "updatedAt")
   private LocalDateTime updatedAt;

   @Column(name = "expiresAt")
   private LocalDateTime expiresAt;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "totalPriceExcludingVat_uuid", referencedColumnName = "uuid")
   private PriceEntity totalPriceExcludingVat;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "priceBreakdown_uuid", referencedColumnName = "uuid")
   private PriceBreakdownEntity priceBreakdown;

   @Column(name = "leasingCompanyId")
   private Integer leasingCompanyId;

   @Column(name = "vatRatePercent")
   private Double vatRatePercent;

   @Column(name = "isDepositApplicable")
   private Boolean isDepositApplicable;

   @Column(name = "agreements", columnDefinition = "TEXT")
   private String agreements;

   // Add the missing link back to SalesOfferEntity. The property name must match
   // mappedBy on
   // SalesOfferEntity.
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "sales_offer_uuid", referencedColumnName = "uuid")
   private SalesOfferEntity salesOffer;
}
