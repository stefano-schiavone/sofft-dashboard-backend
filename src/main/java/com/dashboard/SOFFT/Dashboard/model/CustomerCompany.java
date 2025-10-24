package com.dashboard.SOFFT.Dashboard.model;

import java.util.List;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCompany {

  @Setter(AccessLevel.NONE)
  private String uuid = UUID.randomUUID().toString();

  private String name;

  private String vatNumber;

  // Simplified ID
  private Integer companyContactId;

  // One CustomerCompany can have many Addresses
  private List<Address> addresses;

  // One CustomerCompany can have many Persons
  private List<Person> persons;
}
