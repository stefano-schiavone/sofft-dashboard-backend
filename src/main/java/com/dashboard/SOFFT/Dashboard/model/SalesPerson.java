package com.dashboard.SOFFT.Dashboard.model;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesPerson {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private String name;

  private String email;

  private String phoneNumber;

  private Integer type;

  private Integer id;
}
