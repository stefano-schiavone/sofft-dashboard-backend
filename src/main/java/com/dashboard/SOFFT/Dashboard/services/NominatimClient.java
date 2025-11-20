package com.dashboard.SOFFT.Dashboard.services;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
@Slf4j
public class NominatimClient {

  private final RestTemplate restTemplate = new RestTemplate();

  /**
   * Main and only geocode method. Performs: 1. Full address lookup 2. Relaxed fallback queries 3.
   * POI-normalized fallback 4. City-level fallback
   */
  public Optional<double[]> geocodeFull(String street, String zip, String city, String country) {

    List<String> queries = new ArrayList<>();

    // LEVEL 1 — full structured address
    if (street != null && !street.isBlank()) {
      if (zip != null && !zip.isBlank()) {
        queries.add(street + ", " + zip + " " + city + ", " + country);
      }
      queries.add(street + ", " + city + ", " + country);
    }

    // LEVEL 2 — normalized POI fallbacks
    if (street != null && !street.isBlank()) {
      String normalized = normalizePoiName(street);
      queries.add(normalized + ", " + city + ", " + country);
      queries.add(normalized + " " + city + " " + country);
    }

    // LEVEL 3 — city centroid
    queries.add(city + ", " + country);

    log.info("🔍 Generated {} fallback queries", queries.size());

    // Try each query in order
    for (String q : queries) {

      log.info("🌍 Trying query: {}", q);
      Optional<double[]> result = geocodeSingle(q);

      if (result.isPresent()) {
        log.info("✅ Geocode succeeded using query: '{}'", q);
        return result;
      } else {
        log.warn("❌ No result for fallback query: '{}'", q);
      }

      // Respect the Nominatim 1 request/sec rule
      try {
        Thread.sleep(1100);
      } catch (InterruptedException ignored) {
      }
    }

    log.error("❌ ALL fallback strategies failed for: street='{}', city='{}'", street, city);
    return Optional.empty();
  }

  /** Perform a single direct geocoding attempt */
  private Optional<double[]> geocodeSingle(String query) {
    try {
      if (query == null || query.isBlank()) return Optional.empty();

      URI uri =
          UriComponentsBuilder.fromUriString("https://nominatim.openstreetmap.org/search")
              .queryParam("format", "json")
              .queryParam("q", query.trim())
              .queryParam("limit", 1)
              .queryParam("addressdetails", 0)
              .queryParam("email", "sorryitsauniproject@fontys.com")
              .build()
              .encode()
              .toUri();

      RequestEntity<Void> request =
          RequestEntity.get(uri)
              .header(
                  HttpHeaders.USER_AGENT, "SOFFT-Dashboard/1.0 (sorryitsauniproject@fontys.com)")
              .header(HttpHeaders.ACCEPT, "application/json")
              .build();

      ResponseEntity<String> response = restTemplate.exchange(request, String.class);

      if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
        return Optional.empty();
      }

      String json = response.getBody();
      if (!json.trim().startsWith("[")) {
        return Optional.empty();
      }

      JSONArray arr = new JSONArray(json);
      if (arr.isEmpty()) {
        return Optional.empty();
      }

      double lat = Double.parseDouble(arr.getJSONObject(0).getString("lat"));
      double lon = Double.parseDouble(arr.getJSONObject(0).getString("lon"));

      return Optional.of(new double[] {lat, lon});

    } catch (Exception e) {
      log.error("❌ Error geocoding '{}': {}", query, e.getMessage());
      return Optional.empty();
    }
  }

  /** Converts POI/landmark names to OSM-friendly variants. */
  private String normalizePoiName(String input) {
    if (input == null) return null;

    String x = input.trim();

    return x.replace("Barrio de ", "")
        .replace("Casco Histórico", "Old Town")
        .replace("Parque ", "Park ")
        .replace("Valdés Palace", "Palacio de Valdés");
  }
}
