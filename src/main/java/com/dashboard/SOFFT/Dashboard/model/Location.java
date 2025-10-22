package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Location {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private Boolean isAllowToPickup;

  private Boolean isAllowToView;

  private Address address;
}
