package com.dashboard.SOFFT.Dashboard.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Depot {

   private String uuid;

   private SalesOffer salesOffer;

   private Integer depotId;

   private String name;

   private String companyName;
}
