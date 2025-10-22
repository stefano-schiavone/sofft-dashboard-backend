package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Depot {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private SalesOffer salesOffer;

  private Integer depotId;

  private String name;

  private String companyName;
}
