package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
// import com.dashboard.SOFFT.Dashboard.repository.mapper.AddressMapper;
// import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;
import java.util.List;
import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

// Service manages sales offers, offer lines, and the core sales process.
@Service
@AllArgsConstructor
public class SalesService implements ISalesService {

  private final SalesPersonRepository salesPersonRepository;
  private final SalesOfferRepository salesOfferRepository;
  // private final AddressRepository addressRepository;
  // private final AddressMapper addressMapper;

  public SalesPerson findTopSalesPerson() {
    return salesPersonRepository.findTopSalesPerson();
  }

  // TODO: Fix this method
  @Override
  public String findCountryWithMaxSalesOrders() {
    List<Object[]> results = salesOfferRepository.countOffersPerCountry();
    if (results.isEmpty()) {
      return "Unknown";
    }

    String countryCode = (String) results.get(0)[0];
    if (countryCode == null) {
      return "Unknown";
    }

    Locale locale = new Locale("", countryCode);
    return locale.getDisplayCountry(Locale.ENGLISH);
  }
}
