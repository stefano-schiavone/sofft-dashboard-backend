package com.dashboard.SOFFT.Dashboard.services;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;

import lombok.AllArgsConstructor;

// Service manages sales offers, offer lines, and the core sales process.
@Service
@AllArgsConstructor
public class SalesService implements ISalesService {

    private final SalesPersonRepository salesPersonRepository;
    private final AddressRepository addressRepository;

    public SalesPerson findTopSalesPerson() {
        return salesPersonRepository.findAll().stream().findFirst().orElse(null);
    }

    public String findCountryWithMaxSalesOrders(){
        Address address = addressRepository.findAll().stream().findFirst().orElse(null);
        String country = Locale.forLanguageTag("und-" + address.getCountryCode()).toString();

        return country;

    }
}
