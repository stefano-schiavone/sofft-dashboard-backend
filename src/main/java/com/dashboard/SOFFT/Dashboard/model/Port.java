package com.dashboard.SOFFT.Dashboard.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Port {

   private String uuid;

   private String countryCode;

   private String city;

   private String street;

   private String zipCode;
}
