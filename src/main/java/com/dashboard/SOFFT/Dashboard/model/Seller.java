package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Seller {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private String name;

  private Address address;

  private SalesPerson salesPerson;

  private String companyName;

  private Integer depotId;

  private Integer depositPercent;

  private Integer depositMinimumAmount;
}
