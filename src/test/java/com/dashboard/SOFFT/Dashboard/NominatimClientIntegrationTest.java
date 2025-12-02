package com.dashboard.SOFFT.Dashboard;

import static org.junit.jupiter.api.Assertions.*;

import com.dashboard.SOFFT.Dashboard.services.NominatimClient;
import java.util.Optional;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Integration test that uses the REAL Nominatim API.
 *
 * <p>Disabled by default so it doesn't run in CI. Remove @Disabled to run manually.
 */
class NominatimClientIntegrationTest {

  private final NominatimClient client = new NominatimClient();

  @Test
  @Disabled("Enable manually because this calls the REAL Nominatim API")
  @DisplayName("REAL API: Should return coordinates for a known address")
  void testRealGeocodingCall() {
    Optional<double[]> result = client.geocode("Eindhoven, Netherlands");

    assertTrue(result.isPresent(), "Expected real API to return a result");

    double lat = result.get()[0];
    double lon = result.get()[1];

    System.out.println("REAL LAT = " + lat);
    System.out.println("REAL LON = " + lon);

    // We cannot assert exact values. We only assert they are within expected geographic bounds.
    assertTrue(lat > 50 && lat < 55, "Latitude should be within Netherlands range");
    assertTrue(lon > 4 && lon < 6, "Longitude should be within Netherlands range");
  }
}
