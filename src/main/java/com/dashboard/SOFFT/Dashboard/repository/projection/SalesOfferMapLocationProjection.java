package com.dashboard.SOFFT.Dashboard.repository.projection;

/** Slim projection for map endpoints: only getters we need for rendering + geocoding. */
public interface SalesOfferMapLocationProjection {

  String getSalesOfferUuid();

  String getCustomerCompanyName();

  String getAddressUuid();

  String getAddressCountryCode();

  String getAddressCity();

  String getAddressStreet();

  String getAddressZipCode();

  Double getAddressLatitude();

  Double getAddressLongitude();
}
