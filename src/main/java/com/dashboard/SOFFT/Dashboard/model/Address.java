package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Address {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private Integer contactAddressId;

  private String companyName;

  private String countryCode;

  private String city;

  private String street;

  private String zipCode;

  private String area;

  private Integer type;

  private Double latitude;

  private Double longitude;

  private CustomerCompany customerCompany;
}
