package com.dashboard.SOFFT.Dashboard.services;

import java.net.URI;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Simple Nominatim client for forward geocoding. Important: Set User-Agent or "email" query param
 * to comply with Nominatim usage policy.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NominatimClient {

  private final RestTemplate restTemplate = new RestTemplate();

  public Optional<double[]> geocode(String address) {
    try {
      String query = address == null ? "" : address.trim();
      if (query.isEmpty()) {
        log.debug("Address in geocode is empty: '{}'", address);
        return Optional.empty();
      }

      URI uri =
          UriComponentsBuilder.fromUriString("https://nominatim.openstreetmap.org/search")
              .queryParam("format", "json")
              .queryParam("q", query)
              .queryParam("addressdetails", 0)
              .queryParam("limit", 1)
              .queryParam("email", "sorryitsauniproject@fontys.com")
              .build()
              .toUri();

      log.debug("🌍 Geocoding query: {}", uri);

      RequestEntity<Void> req =
          RequestEntity.get(uri)
              .header(HttpHeaders.USER_AGENT, "SOFFT-Dashboard/1.0 (+https://yourdomain.example)")
              .header(HttpHeaders.ACCEPT, "application/json")
              .build();

      ResponseEntity<String> resp = restTemplate.exchange(req, String.class);

      log.debug("🌍 Response status: {}", resp.getStatusCode());
      log.debug("🌍 Response body: {}", resp.getBody());

      if (resp.getStatusCode() != HttpStatus.OK || resp.getBody() == null) {
        return Optional.empty();
      }

      String json = resp.getBody();
      if (json == null || json.length() < 5) return Optional.empty();

      int latIdx = json.indexOf("\"lat\"");
      int lonIdx = json.indexOf("\"lon\"");
      if (latIdx == -1 || lonIdx == -1) {
        log.warn("⚠️ No lat/lon found in JSON: {}", json);
        return Optional.empty();
      }

      String latSub = json.substring(latIdx, Math.min(latIdx + 60, json.length()));
      String lonSub = json.substring(lonIdx, Math.min(lonIdx + 60, json.length()));

      String latStr = latSub.replaceAll(".*?\"lat\"\\s*:\\s*\"([^\"]+)\".*", "$1");
      String lonStr = lonSub.replaceAll(".*?\"lon\"\\s*:\\s*\"([^\"]+)\".*", "$1");

      double lat = Double.parseDouble(latStr);
      double lon = Double.parseDouble(lonStr);

      log.debug("✅ Parsed lat={}, lon={}", lat, lon);

      return Optional.of(new double[] {lat, lon});

    } catch (Exception e) {
      log.error("❌ Geocoding failed for address '{}': {}", address, e.getMessage(), e);
      return Optional.empty();
    }
  }
}
