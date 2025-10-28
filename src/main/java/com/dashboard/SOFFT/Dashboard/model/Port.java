package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Port {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private String countryCode;

  private String city;

  private String street;

  private String zipCode;
}
