package com.dashboard.SOFFT.Dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lightweight DTO returned by /sales/locations for the map. Only minimal fields are included
 * (coordinates, small address, company name, and UUIDs).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesOfferMapLocationDto {
  private String salesOfferUuid;

  // customer company
  private String customerCompanyName;

  // address
  private String addressUuid;
  private String addressCountryCode;
  private String addressCity;
  private String addressStreet;
  private String addressZipCode;

  // coordinates (nullable if still unresolved)
  private Double addressLatitude;
  private Double addressLongitude;
}
