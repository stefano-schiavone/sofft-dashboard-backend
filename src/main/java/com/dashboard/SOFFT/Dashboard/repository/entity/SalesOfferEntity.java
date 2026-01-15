package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import lombok.*;

@Entity
@Table(name = "sales_offer", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesOfferEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @Column(name = "ticket_id")
   private Integer ticketId;

   @Column(name = "reference_id", length = 30)
   private String referenceId;

   @Column(name = "status")
   private Integer status;

   @Column(name = "expires_at")
   private LocalDateTime expiresAt;

   @Column(name = "currency", length = 10)
   private String currency;

   @Column(name = "exchange_rate", precision = 18, scale = 6)
   private BigDecimal exchangeRate;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "discount_uuid", referencedColumnName = "uuid")
   private DiscountEntity discount;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "customerCompany_uuid", referencedColumnName = "uuid")
   private CustomerCompanyEntity customerCompany;

   // One SalesOffer has many SalesOfferLines - inverse side
   @OneToMany(mappedBy = "salesOffer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
   private List<SalesOfferLineEntity> salesOfferLines = new ArrayList<>();

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "salesPerson_uuid", referencedColumnName = "uuid")
   private SalesPersonEntity salesPerson;

   @Column(name = "created_at")
   private LocalDateTime createdAt;

   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "totalPriceExcludingVat_uuid", referencedColumnName = "uuid")
   private PriceEntity totalPriceExcludingVat;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "priceBreakdown_uuid", referencedColumnName = "uuid")
   private PriceBreakdownEntity priceBreakdown;
}
