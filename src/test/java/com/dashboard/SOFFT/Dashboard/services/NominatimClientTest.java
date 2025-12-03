package com.dashboard.SOFFT.Dashboard.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.dashboard.SOFFT.Dashboard.repository.projection.SalesOfferMapLocationProjection;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

class NominatimClientTest {

  private RestTemplate restTemplate;
  private NominatimClient client;

  @BeforeEach
  void setup() {
    restTemplate = mock(RestTemplate.class);

    // override pause() to skip Thread.sleep
    client =
        new NominatimClient(restTemplate) {
          @Override
          protected void pause() {}
        };
  }

  @Test
  @DisplayName("buildQueries should generate correct fallback order from projection")
  void testQueryGenerationFromProjection() {
    SalesOfferMapLocationProjection proj =
        new SalesOfferMapLocationProjection() {
          public String getSalesOfferUuid() {
            return "so-1";
          }

          public String getCustomerCompanyName() {
            return "Acme";
          }

          public String getAddressUuid() {
            return "addr-1";
          }

          public String getAddressCountryCode() {
            return "Netherlands";
          } // using full name for tests

          public String getAddressCity() {
            return "Eindhoven";
          }

          public String getAddressStreet() {
            return "Station Square";
          }

          public String getAddressZipCode() {
            return "56000";
          }

          public Double getAddressLatitude() {
            return null;
          }

          public Double getAddressLongitude() {
            return null;
          }
        };

    List<String> queries =
        client.buildQueries(
            proj.getAddressStreet(),
            proj.getAddressZipCode(),
            proj.getAddressCity(),
            proj.getAddressCountryCode());

    assertEquals(5, queries.size());
    assertEquals("Station Square, 56000 Eindhoven, Netherlands", queries.get(0));
    assertEquals("Station Square, Eindhoven, Netherlands", queries.get(1));
    assertEquals("Station Square, Eindhoven, Netherlands", queries.get(2)); // normalized
    assertEquals("Station Square Eindhoven Netherlands", queries.get(3));
    assertEquals("Eindhoven, Netherlands", queries.get(4));
  }

  @Test
  @DisplayName("geocodeSingle should return valid coordinates")
  void testGeocodeSingleSuccess() {
    String json = "[{\"lat\":52.1,\"lon\":5.2}]";

    when(restTemplate.exchange(any(RequestEntity.class), eq(String.class)))
        .thenReturn(new ResponseEntity<>(json, HttpStatus.OK));

    Optional<double[]> result = client.geocodeSingle("Eindhoven Netherlands");

    assertTrue(result.isPresent());
    assertEquals(52.1, result.get()[0]);
    assertEquals(5.2, result.get()[1]);
  }

  @Test
  @DisplayName("geocodeSingle should return empty on HTTP error")
  void testHttpError() {
    when(restTemplate.exchange(any(), eq(String.class)))
        .thenReturn(new ResponseEntity<>(null, HttpStatus.BAD_REQUEST));

    assertTrue(client.geocodeSingle("Eindhoven").isEmpty());
  }

  @Test
  @DisplayName("geocodeFull should try multiple fallbacks using projection data")
  void testFallbackLogicUsingProjection() {
    SalesOfferMapLocationProjection proj =
        new SalesOfferMapLocationProjection() {
          public String getSalesOfferUuid() {
            return "so-2";
          }

          public String getCustomerCompanyName() {
            return "Acme";
          }

          public String getAddressUuid() {
            return "addr-2";
          }

          public String getAddressCountryCode() {
            return "Country";
          }

          public String getAddressCity() {
            return "City";
          }

          public String getAddressStreet() {
            return "Foo";
          }

          public String getAddressZipCode() {
            return "123";
          }

          public Double getAddressLatitude() {
            return null;
          }

          public Double getAddressLongitude() {
            return null;
          }
        };

    when(restTemplate.exchange(any(), eq(String.class)))
        .thenReturn(new ResponseEntity<>("[]", HttpStatus.OK)) // fail 1
        .thenReturn(new ResponseEntity<>("[]", HttpStatus.OK)) // fail 2
        .thenReturn(new ResponseEntity<>("[{\"lat\":10,\"lon\":20}]", HttpStatus.OK)); // success 3

    Optional<double[]> res =
        client.geocodeFull(
            proj.getAddressStreet(),
            proj.getAddressZipCode(),
            proj.getAddressCity(),
            proj.getAddressCountryCode());

    assertTrue(res.isPresent());
    assertEquals(10, res.get()[0]);
    assertEquals(20, res.get()[1]);
  }

  @Test
  @DisplayName("URI should contain correct parameters when using projection values")
  void testUriConstructionFromProjection() {
    SalesOfferMapLocationProjection proj =
        new SalesOfferMapLocationProjection() {
          public String getSalesOfferUuid() {
            return "so-3";
          }

          public String getCustomerCompanyName() {
            return "Acme";
          }

          public String getAddressUuid() {
            return "addr-3";
          }

          public String getAddressCountryCode() {
            return "Netherlands";
          }

          public String getAddressCity() {
            return "Eindhoven";
          }

          public String getAddressStreet() {
            return "Test";
          }

          public String getAddressZipCode() {
            return "";
          }

          public Double getAddressLatitude() {
            return null;
          }

          public Double getAddressLongitude() {
            return null;
          }
        };

    when(restTemplate.exchange(any(), eq(String.class)))
        .thenReturn(new ResponseEntity<>("[{\"lat\":10,\"lon\":20}]", HttpStatus.OK));

    client.geocodeFull(
        proj.getAddressStreet(),
        proj.getAddressZipCode(),
        proj.getAddressCity(),
        proj.getAddressCountryCode());

    @SuppressWarnings("rawtypes")
    ArgumentCaptor<RequestEntity> captor = ArgumentCaptor.forClass(RequestEntity.class);
    verify(restTemplate).exchange(captor.capture(), eq(String.class));

    URI uri = captor.getValue().getUrl();

    assertTrue(uri.toString().contains("format=json"));
    assertTrue(uri.toString().contains("limit=1"));
    assertTrue(uri.toString().contains("email=sorryitsauniproject@fontys.com"));
  }
}
