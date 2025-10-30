package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.AddressMapper;
import com.dashboard.SOFFT.Dashboard.repository.mapper.SalesPersonMapper;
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
  private final SalesOfferOrderRepository salesOfferOrderRepository;
  private final AddressRepository addressRepository;
  private final AddressMapper addressMapper;
  private final SalesPersonMapper salesPersonMapper;

  @Override
  public SalesPerson findTopSalesPerson() {
      SalesPersonEntity salesPersonEntity = salesPersonRepository.findTopSalesPerson();
      return salesPersonMapper.toModel(salesPersonEntity);
  }
}
