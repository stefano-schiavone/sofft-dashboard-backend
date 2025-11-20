package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.dto.SalesOfferMapLocationDto;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import java.util.List;

public interface ISalesService {
  SalesPerson findTopSalesPerson();

  List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso);

  List<String> GetSalesOfferLocations();
}
