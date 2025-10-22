package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Price {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private String currency;

  private Double amount;
}
