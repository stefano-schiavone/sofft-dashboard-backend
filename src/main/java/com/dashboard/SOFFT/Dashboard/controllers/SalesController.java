package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.SalesOfferMapLocationDto;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
@AllArgsConstructor
public class SalesController {
   private final ISalesService salesService;

   @GetMapping("/top-seller")
   // @PreAuthorize("hasAuthority('ROLE_USER')")
   public ResponseEntity<SalesPerson> getTopSeller() {
      SalesPerson returnSeller = salesService.findTopSalesPerson();
      return ResponseEntity.ok(returnSeller);
   }

   /**
    * Returns sales offer locations.
    * Optional parameters:
    * - country: ISO code (DEU, FRA, ...)
    * - startDate / endDate: ISO date-time (e.g. 2025-10-01T00:00:00)
    *
    * Example:
    * /sales/locations?country=DEU&startDate=2025-10-01T00:00:00&endDate=2025-11-01T00:00:00
    */
   @GetMapping("/locations")
   // @PreAuthorize("hasAuthority('ROLE_USER')")
   public ResponseEntity<List<SalesOfferMapLocationDto>> getSalesOfferLocations(
         @RequestParam(value = "country", required = false) String countryIso,
         @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
         @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

      // If start provided but end omitted, use now as end (behaviour consistent with
      // other controllers)
      if (startDate != null && endDate == null) {
         endDate = LocalDateTime.now();
      }

      var locations = salesService.findAllSalesOfferLocations(countryIso, startDate, endDate);
      return ResponseEntity.ok(locations);
   }

   /**
    * Returns a map of country_code -> number of offers.
    * Optional date range filters accepted (startDate, endDate).
    * Example:
    * /sales/numbers?startDate=2025-10-01T00:00:00&endDate=2025-11-01T00:00:00
    */
   @GetMapping("/numbers")
   // @PreAuthorize("hasAuthority('ROLE_USER')")
   public ResponseEntity<HashMap<String, Integer>> getSalesOfferNumbers(
         @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
         @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

      if (startDate != null && endDate == null) {
         endDate = LocalDateTime.now();
      }

      HashMap<String, Integer> numbersMap = salesService.getSalesOfferNumbers(startDate, endDate);
      return ResponseEntity.ok(numbersMap);
   }
}
