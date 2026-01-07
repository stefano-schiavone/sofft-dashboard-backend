package com.dashboard.SOFFT.Dashboard.model;

import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCompany {

   private String uuid;

   private String name;

   private String vatNumber;

   // Simplified ID
   private Integer companyContactId;

   // One CustomerCompany can have many Addresses
   private List<Address> addresses;

   // One CustomerCompany can have many Persons
   private List<Person> persons;
}
