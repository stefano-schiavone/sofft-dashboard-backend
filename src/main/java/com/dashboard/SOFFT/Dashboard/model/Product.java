package com.dashboard.SOFFT.Dashboard.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Product {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private Integer id;

  private Integer truckId;

  private String productType;

  private String brand;

  private String model;

  private String type;

  private String configuration;

  private String imageUrl;

  private String status;

  private String color;

  private LocalDateTime firstRegistrationDate;

  private LocalDateTime productionDate;

  private Integer mileage;

  private Double enginePower;

  private String licenseplate;

  private Location location;

  private String vin;

  private Seller seller;

  private Depot depot;
}
