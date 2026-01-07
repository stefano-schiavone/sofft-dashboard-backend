package com.dashboard.SOFFT.Dashboard.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Location {

   private String uuid;

   private Boolean isAllowToPickup;

   private Boolean isAllowToView;

   private Address address;
}
