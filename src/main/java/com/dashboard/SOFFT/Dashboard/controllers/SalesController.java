package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.SalesOfferMapLocationDto;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sales")
@AllArgsConstructor
public class SalesController {
  private final ISalesService salesService;

  @GetMapping("/top-seller")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<SalesPerson> getTopSeller() {
    SalesPerson returnSeller = salesService.findTopSalesPerson();
    return ResponseEntity.ok(returnSeller);
  }

  /** Returns sales offer locations. Optional country ISO filter: /sales/locations?country=DEU */
  @GetMapping("/locations")
  // @PreAuthorize("hasRole('USER')")
  public ResponseEntity<List<SalesOfferMapLocationDto>> getSalesOfferLocations(
      @RequestParam(value = "country", required = false) String countryIso) {
    var locations = salesService.findAllSalesOfferLocations(countryIso);
    return ResponseEntity.ok(locations);
  }
}
