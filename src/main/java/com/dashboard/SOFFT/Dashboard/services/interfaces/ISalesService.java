package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.dto.SalesOfferMapLocationDto;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

public interface ISalesService {
   SalesPerson findTopSalesPerson();

   List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso);

   // New overloaded method to support optional date range filtering
   List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso, LocalDateTime startDate,
         LocalDateTime endDate);

   // Returns counts per country (countryCode -> offers count) optionally filtered
   // by date range
   HashMap<String, Integer> getSalesOfferNumbers(LocalDateTime startDate, LocalDateTime endDate);

   // Existing method
   List<String> GetSalesOfferLocations();
}
