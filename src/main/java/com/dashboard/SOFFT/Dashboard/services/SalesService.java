package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.repository.mapper.AddressMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;
import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

// Service manages sales offers, offer lines, and the core sales process.
@Service
@AllArgsConstructor
public class SalesService implements ISalesService {

  private final SalesPersonRepository salesPersonRepository;
  private final AddressRepository addressRepository;
  private final AddressMapper addressMapper;

  public SalesPerson findTopSalesPerson() {
    return salesPersonRepository.findTopSalesPerson();
  }

  public String findCountryWithMaxSalesOrders() {
    Address address =
        addressMapper.toModel(addressRepository.findAll().stream().findFirst().orElse(null));
    String country = Locale.forLanguageTag("und-" + address.getCountryCode()).toString();

    return country;
  }
}
