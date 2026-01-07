package com.dashboard.SOFFT.Dashboard.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Seller {

   private String uuid;

   private String name;

   private Address address;

   private SalesPerson salesPerson;

   private String companyName;

   private Integer depotId;

   private Integer depositPercent;

   private Integer depositMinimumAmount;
}
