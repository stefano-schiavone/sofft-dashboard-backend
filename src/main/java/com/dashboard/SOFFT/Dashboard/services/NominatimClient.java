package com.dashboard.SOFFT.Dashboard.services;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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

import com.dashboard.SOFFT.Dashboard.model.Address;

@Component
@RequiredArgsConstructor
@Slf4j
public class NominatimClient {

   private final RestTemplate restTemplate;

   private static final String EMAIL = "sorryitsauniproject@fontys.com";

   private static final Map<String, String> COUNTRY_MAP = Map.ofEntries(
         Map.entry("DE", "Germany"),
         Map.entry("DEU", "Germany"),
         Map.entry("FR", "France"),
         Map.entry("FRA", "France"),
         Map.entry("ES", "Spain"),
         Map.entry("ESP", "Spain"),
         Map.entry("IT", "Italy"),
         Map.entry("ITA", "Italy"),
         Map.entry("NL", "Netherlands"),
         Map.entry("NLD", "Netherlands"),
         Map.entry("BE", "Belgium"),
         Map.entry("BEL", "Belgium"),
         Map.entry("PT", "Portugal"),
         Map.entry("PRT", "Portugal"),
         Map.entry("AT", "Austria"),
         Map.entry("AUT", "Austria"),
         Map.entry("CH", "Switzerland"),
         Map.entry("CHE", "Switzerland"),
         Map.entry("GB", "United Kingdom"),
         Map.entry("GBR", "United Kingdom"),
         Map.entry("UK", "United Kingdom"),
         Map.entry("IE", "Ireland"),
         Map.entry("IRL", "Ireland"),
         Map.entry("DK", "Denmark"),
         Map.entry("DNK", "Denmark"),
         Map.entry("SE", "Sweden"),
         Map.entry("SWE", "Sweden"),
         Map.entry("NO", "Norway"),
         Map.entry("NOR", "Norway"),
         Map.entry("FI", "Finland"),
         Map.entry("FIN", "Finland"),
         Map.entry("PL", "Poland"),
         Map.entry("POL", "Poland"),
         Map.entry("CZ", "Czechia"),
         Map.entry("CZE", "Czechia"),
         Map.entry("SK", "Slovakia"),
         Map.entry("SVK", "Slovakia"),
         Map.entry("HU", "Hungary"),
         Map.entry("HUN", "Hungary"),
         Map.entry("RO", "Romania"),
         Map.entry("ROU", "Romania"),
         Map.entry("BG", "Bulgaria"),
         Map.entry("BGR", "Bulgaria"),
         Map.entry("HR", "Croatia"),
         Map.entry("HRV", "Croatia"),
         Map.entry("RS", "Serbia"),
         Map.entry("SRB", "Serbia"),
         Map.entry("SI", "Slovenia"),
         Map.entry("SVN", "Slovenia"),
         Map.entry("AL", "Albania"),
         Map.entry("ALB", "Albania"),
         Map.entry("US", "United States"),
         Map.entry("USA", "United States"),
         Map.entry("CA", "Canada"),
         Map.entry("CAN", "Canada"),
         Map.entry("MX", "Mexico"),
         Map.entry("MEX", "Mexico"),
         Map.entry("BR", "Brazil"),
         Map.entry("BRA", "Brazil"),
         Map.entry("AR", "Argentina"),
         Map.entry("ARG", "Argentina"),
         Map.entry("CL", "Chile"),
         Map.entry("CHL", "Chile"),
         Map.entry("CO", "Colombia"),
         Map.entry("COL", "Colombia"),
         Map.entry("CN", "China"),
         Map.entry("CHN", "China"),
         Map.entry("JP", "Japan"),
         Map.entry("JPN", "Japan"),
         Map.entry("KR", "South Korea"),
         Map.entry("KOR", "South Korea"),
         Map.entry("IN", "India"),
         Map.entry("IND", "India"),
         Map.entry("HK", "Hong Kong"),
         Map.entry("HKG", "Hong Kong"),
         Map.entry("SG", "Singapore"),
         Map.entry("SGP", "Singapore"),
         Map.entry("TH", "Thailand"),
         Map.entry("THA", "Thailand"),
         Map.entry("ID", "Indonesia"),
         Map.entry("IDN", "Indonesia"),
         Map.entry("MY", "Malaysia"),
         Map.entry("MYS", "Malaysia"),
         Map.entry("PH", "Philippines"),
         Map.entry("PHL", "Philippines"),
         Map.entry("VN", "Vietnam"),
         Map.entry("VNM", "Vietnam"),
         Map.entry("AE", "United Arab Emirates"),
         Map.entry("ARE", "United Arab Emirates"),
         Map.entry("SA", "Saudi Arabia"),
         Map.entry("SAU", "Saudi Arabia"),
         Map.entry("IL", "Israel"),
         Map.entry("ISR", "Israel"),
         Map.entry("TR", "Turkey"),
         Map.entry("TUR", "Turkey"),
         Map.entry("ZA", "South Africa"),
         Map.entry("ZAF", "South Africa"),
         Map.entry("EG", "Egypt"),
         Map.entry("EGY", "Egypt"),
         Map.entry("MA", "Morocco"),
         Map.entry("MAR", "Morocco"),
         Map.entry("NG", "Nigeria"),
         Map.entry("NGA", "Nigeria"));

   public Optional<double[]> geocodeFull(String street, String zip, String city, String country) {
      String countryFull = COUNTRY_MAP.getOrDefault(country, country); // fallback to whatever is passed
      List<String> queries = buildQueries(street, zip, city, countryFull);
      log.info("Generated {} fallback queries", queries.size());

      for (String q : queries) {
         log.info("Trying query: {}", q);
         Optional<double[]> result = geocodeSingle(q);

         if (result.isPresent()) {
            log.info("✔ Geocode succeeded on query '{}'", q);
            return result;
         }

         pause(); // 1s delay for real API
      }

      log.error("All fallback queries failed for street={}, city={}", street, city);
      return Optional.empty();
   }

   /** Minimal geocodeWithRateLimit */
   public GeocodeResult geocodeWithRateLimit(Address a) {
      try {

         Optional<double[]> coords = geocodeFull(a.getStreet(), a.getZipCode(), a.getCity(), a.getCountryCode());
         if (coords.isPresent()) {
            double[] c = coords.get();
            return GeocodeResult.success(c[0], c[1], "nominatim");
         } else {
            // No coordinates found -> treat as permanent failure (or change to retryable if
            // you prefer)
            return GeocodeResult.failure("no results");
         }
      } catch (Exception ex) {
         // If something unexpected happened, mark as retryable to avoid losing the
         // record.
         // You can make this more precise by checking exception types (e.g. rate limit).
         log.warn("geocodeWithRateLimit: unexpected error: {}", ex.getMessage());
         return GeocodeResult.retryable(ex.getMessage());
      }
   }

   /** Extracted – testable without API */
   protected List<String> buildQueries(String street, String zip, String city, String country) {
      List<String> queries = new ArrayList<>();

      if (street != null && !street.isBlank()) {
         if (zip != null && !zip.isBlank()) {
            queries.add(street + ", " + zip + " " + city + ", " + country);
         }
         queries.add(street + ", " + city + ", " + country);
      }

      if (street != null && !street.isBlank()) {
         String norm = normalizePoiName(street);
         queries.add(norm + ", " + city + ", " + country);
         queries.add(norm + " " + city + " " + country);
      }

      queries.add(city + ", " + country);

      return queries;
   }

   /** Extracted – testable */
   protected String normalizePoiName(String s) {
      if (s == null)
         return null;

      return s.trim()
            .replace("Barrio de ", "")
            .replace("Casco Histórico", "Old Town")
            .replace("Parque ", "Park ")
            .replace("Valdés Palace", "Palacio de Valdés");
   }

   /** One single Nominatim query */
   protected Optional<double[]> geocodeSingle(String query) {
      try {
         if (query == null || query.isBlank())
            return Optional.empty();

         URI uri = buildUri(query);
         RequestEntity<Void> req = buildRequest(uri);

         ResponseEntity<String> res = restTemplate.exchange(req, String.class);

         if (res.getStatusCode() != HttpStatus.OK || res.getBody() == null) {
            return Optional.empty();
         }

         JSONArray arr = new JSONArray(res.getBody());
         // Use length() to be compatible with older org.json implementations
         if (arr.length() == 0)
            return Optional.empty();

         double lat = arr.getJSONObject(0).getDouble("lat");
         double lon = arr.getJSONObject(0).getDouble("lon");

         return Optional.of(new double[] { lat, lon });

      } catch (Exception e) {
         log.warn("Error geocoding '{}': {}", query, e.getMessage());
         return Optional.empty();
      }
   }

   private URI buildUri(String query) {
      return UriComponentsBuilder.fromHttpUrl("https://nominatim.openstreetmap.org/search")
            .queryParam("format", "json")
            .queryParam("q", query.trim())
            .queryParam("limit", 1)
            .queryParam("addressdetails", 0)
            .queryParam("email", EMAIL)
            .build()
            .encode()
            .toUri();
   }

   private RequestEntity<Void> buildRequest(URI uri) {
      return RequestEntity.get(uri)
            .header(HttpHeaders.USER_AGENT, "SOFFT-Dashboard/1.0 (" + EMAIL + ")")
            .header(HttpHeaders.ACCEPT, "application/json")
            .build();
   }

   /** Extracted so tests can override */
   protected void pause() {
      try {
         Thread.sleep(1100);
      } catch (InterruptedException ignored) {
      }
   }
}
