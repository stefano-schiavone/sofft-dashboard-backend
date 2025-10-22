package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Delivery {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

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
