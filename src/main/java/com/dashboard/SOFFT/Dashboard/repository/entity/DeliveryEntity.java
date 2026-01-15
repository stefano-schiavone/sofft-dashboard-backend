package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "delivery", schema = "dbo")
@NoArgsConstructor // Needed for JPA
@Getter
@Setter
@AllArgsConstructor
public class DeliveryEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   // Many deliveries can reference one "from" address
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "from_address_uuid", referencedColumnName = "uuid", nullable = false)
   private AddressEntity fromAddress;

   // Many deliveries can reference one "to" address
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "to_address_uuid", referencedColumnName = "uuid", nullable = false)
   private AddressEntity toAddress;

   @Column(name = "incoterm", length = 10)
   private String incoterm;

   @Column(name = "destination_country_code", length = 10)
   private String destinationCountryCode;

   @Column(name = "transport_days")
   private Integer transportDays;

   @Column(name = "original_price")
   private Double originalPrice;

   @Column(name = "price")
   private Double price;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "shipping_uuid", referencedColumnName = "uuid")
   private ShippingEntity shipping;
}
