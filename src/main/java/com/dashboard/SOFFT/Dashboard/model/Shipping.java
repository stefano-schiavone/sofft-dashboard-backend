package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Shipping {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  // Port of Loading
  private Port portOfLoading;

  // Port of Destination
  private Port portOfDestination;
}
