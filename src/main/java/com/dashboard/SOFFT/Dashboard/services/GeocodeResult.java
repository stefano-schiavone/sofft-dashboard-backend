package com.dashboard.SOFFT.Dashboard.services;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GeocodeResult {
   private final boolean success;
   private final boolean retryable;
   private final double lat;
   private final double lon;
   private final String provider;
   private final String error;

   private GeocodeResult(boolean success, boolean retryable, double lat, double lon, String provider, String error) {
      this.success = success;
      this.retryable = retryable;
      this.lat = lat;
      this.lon = lon;
      this.provider = provider;
      this.error = error;
   }

   public static GeocodeResult success(double lat, double lon, String provider) {
      return new GeocodeResult(true, false, lat, lon, provider, null);
   }

   public static GeocodeResult retryable(String error) {
      return new GeocodeResult(false, true, 0.0, 0.0, null, error);
   }

   public static GeocodeResult failure(String error) {
      return new GeocodeResult(false, false, 0.0, 0.0, null, error);
   }
}
