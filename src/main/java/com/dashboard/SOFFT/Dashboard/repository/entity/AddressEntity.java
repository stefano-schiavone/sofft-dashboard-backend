package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

import lombok.*;

@Entity
@Table(name = "address", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddressEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid;

   @Column(name = "contact_address_id")
   private Integer contactAddressId;

   @Column(name = "company_name", nullable = false, length = 50)
   private String companyName;

   @Column(name = "country_code", length = 5)
   private String countryCode;

   @Column(name = "city", length = 50)
   private String city;

   @Column(name = "street", length = 60)
   private String street;

   @Column(name = "zip_code", length = 10)
   private String zipCode;

   @Column(name = "area", length = 10)
   private String area;

   @Column(name = "type")
   private Integer type;

   // new columns for geolocation
   @Column(name = "latitude", precision = 10, scale = 7)
   private BigDecimal latitude;

   @Column(name = "longitude", precision = 10, scale = 7)
   private BigDecimal longitude;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "customer_company_uuid", nullable = true)
   private CustomerCompanyEntity customerCompany;

   @Column(name = "geocode_status")
   private String geocodeStatus;
}
