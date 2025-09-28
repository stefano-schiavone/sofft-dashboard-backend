package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "id")
  private Integer id;

  @Column(name = "truckId")
  private Integer truckId;

  @Column(name = "productType", length = 50)
  private String productType;

  @Column(name = "brand", length = 50)
  private String brand;

  @Column(name = "model", length = 50)
  private String model;

  @Column(name = "type", length = 50)
  private String type;

  @Column(name = "configuration", length = 50)
  private String configuration;

  @Column(name = "imageUrl", length = 2096)
  private String imageUrl;

  @Column(name = "status", length = 50)
  private String status;

  @Column(name = "color", length = 20)
  private String color;

  @Column(name = "firstRegistrationDate")
  private LocalDateTime firstRegistrationDate;

  @Column(name = "productionDate")
  private LocalDateTime productionDate;

  @Column(name = "mileage")
  private Integer mileage;

  @Column(name = "enginePower")
  private Double enginePower;

  @Column(name = "licenseplate", length = 20)
  private String licenseplate;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "location_uuid", referencedColumnName = "uuid")
  private Location location;

  @Column(name = "vin", length = 255)
  private String vin;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "seller_uuid", referencedColumnName = "uuid")
  private Seller seller;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "depot_uuid", referencedColumnName = "uuid")
  private Depot depot;
}
