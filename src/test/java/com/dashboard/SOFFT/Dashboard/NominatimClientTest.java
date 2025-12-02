package com.dashboard.SOFFT.Dashboard;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.dashboard.SOFFT.Dashboard.services.NominatimClient;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

class NominatimClientTest {

  @Mock private RestTemplate restTemplate;

  private NominatimClient nominatimClient;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Because your real class instantiates its own RestTemplate,
    // we need reflection to replace it for the test.
    this.nominatimClient = new NominatimClient();

    try {
      var field = NominatimClient.class.getDeclaredField("restTemplate");
      field.setAccessible(true);
      field.set(nominatimClient, restTemplate);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  @DisplayName("Should return coordinates when JSON contains valid lat/lon")
  void testGeocodeSuccess() {
    // Given
    String json =
        """
        [{
          "lat": "52.5200",
          "lon": "13.4050"
        }]
        """;

    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenReturn(new ResponseEntity<>(json, HttpStatus.OK));

    // When
    Optional<double[]> result = nominatimClient.geocode("Berlin, Germany");

    // Then
    assertTrue(result.isPresent());
    assertEquals(52.52, result.get()[0]);
    assertEquals(13.405, result.get()[1]);
  }

  @Test
  @DisplayName("Should return empty when address is null or empty")
  void testGeocodeEmptyAddress() {
    assertTrue(nominatimClient.geocode(null).isEmpty());
    assertTrue(nominatimClient.geocode("  ").isEmpty());
  }

  @Test
  @DisplayName("Should return empty when HTTP status is not OK")
  void testGeocodeHttpError() {
    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenReturn(new ResponseEntity<>(null, HttpStatus.BAD_REQUEST));

    Optional<double[]> res = nominatimClient.geocode("Berlin");
    assertTrue(res.isEmpty());
  }

  @Test
  @DisplayName("Should return empty when JSON is missing lat/lon fields")
  void testGeocodeMissingLatLon() {
    String json =
        """
        [{
          "display_name": "Some Place"
        }]
        """;

    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenReturn(new ResponseEntity<>(json, HttpStatus.OK));

    Optional<double[]> res = nominatimClient.geocode("Some place");
    assertTrue(res.isEmpty());
  }

  @Test
  @DisplayName("Should return empty when JSON is too short")
  void testGeocodeShortJson() {
    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenReturn(new ResponseEntity<>("[]", HttpStatus.OK));

    Optional<double[]> res = nominatimClient.geocode("Amsterdam");
    assertTrue(res.isEmpty());
  }

  @Test
  @DisplayName("Should return empty when lat/lon values cannot be parsed")
  void testGeocodeInvalidLatLon() {
    String json =
        """
        [{
          "lat": "not_a_number",
          "lon": "???"
        }]
        """;

    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenReturn(new ResponseEntity<>(json, HttpStatus.OK));

    Optional<double[]> res = nominatimClient.geocode("Berlin");
    assertTrue(res.isEmpty());
  }

  @Test
  @DisplayName("Should return empty when RestTemplate throws exception")
  void testGeocodeRestTemplateException() {
    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenThrow(new RuntimeException("Connection failed"));

    Optional<double[]> res = nominatimClient.geocode("Paris");
    assertTrue(res.isEmpty());
  }

  @Test
  @DisplayName("Should build correct Nominatim URI")
  void testCorrectUriConstruction() {

    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenReturn(
            new ResponseEntity<>(
                """
                [{"lat":"10","lon":"20"}]
                """,
                HttpStatus.OK));

    nominatimClient.geocode("Eindhoven Netherlands");

    // Capture the request
    var captor = org.mockito.ArgumentCaptor.forClass(RequestEntity.class);
    verify(restTemplate).exchange(captor.capture(), eq(String.class));

    RequestEntity<?> req = captor.getValue();
    URI uri = req.getUrl();

    assertTrue(uri.toString().contains("format=json"));
    assertTrue(uri.toString().contains("q=Eindhoven"));
    assertTrue(uri.toString().contains("addressdetails=0"));
    assertTrue(uri.toString().contains("limit=1"));
    assertTrue(uri.toString().contains("email=sorryitsauniproject@fontys.com"));

    assertEquals(
        "SOFFT-Dashboard/1.0 (+https://yourdomain.example)",
        req.getHeaders().getFirst(HttpHeaders.USER_AGENT));
  }
}
