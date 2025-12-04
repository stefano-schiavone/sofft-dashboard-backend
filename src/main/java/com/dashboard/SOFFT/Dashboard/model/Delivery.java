package com.dashboard.SOFFT.Dashboard.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Delivery {

   private String uuid;

   // Many deliveries can reference one "from" address
   private Address fromAddress;

   // Many deliveries can reference one "to" address
   private Address toAddress;

   private String incoterm;

   private String destinationCountryCode;

   private Integer transportDays;

   private Double originalPrice;

   private Double price;

   private Shipping shipping;
}
