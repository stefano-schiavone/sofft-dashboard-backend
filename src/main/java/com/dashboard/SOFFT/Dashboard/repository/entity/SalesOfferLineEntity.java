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

   @Column(name = "reserved_until")
   private LocalDateTime reservedUntil;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "product_uuid", referencedColumnName = "uuid")
   private ProductEntity product;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "product_price_uuid", referencedColumnName = "uuid")
   private PriceEntity productPrice;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "delivery_uuid", referencedColumnName = "uuid")
   private DeliveryEntity delivery;

   @Column(name = "note", columnDefinition = "TEXT")
   private String note;

   @Column(name = "financing_type", length = 50)
   private String financingType;

   @Column(name = "is_product_seen_physically")
   private Boolean isProductSeenPhysically;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "cross_sell_products_uuid", referencedColumnName = "uuid")
   private CrossSellProductEntity crossSellProducts;

   @Column(name = "ticket_id")
   private Integer ticketId;

   @Column(name = "status_description", length = 20)
   private String statusDescription;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "customer_company_uuid", referencedColumnName = "uuid")
   private CustomerCompanyEntity customerCompany;

   @Column(name = "created_at")
   private LocalDateTime createdAt;

   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   @Column(name = "expires_at")
   private LocalDateTime expiresAt;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "total_price_excluding_vat_uuid", referencedColumnName = "uuid")
   private PriceEntity totalPriceExcludingVat;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "price_breakdown_uuid", referencedColumnName = "uuid")
   private PriceBreakdownEntity priceBreakdown;

   @Column(name = "leasing_company_id")
   private Integer leasingCompanyId;

   @Column(name = "vat_rate_percent")
   private Double vatRatePercent;

   @Column(name = "is_deposit_applicable")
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
