package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.mapper.AddressMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAddressService;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AddressService implements IAddressService {

  private final AddressRepository addressRepository;
  private final AddressMapper addressMapper;

  @Override
  public List<Address> getAllAddresses() {
    return addressMapper.toModel(addressRepository.findAll());
  }

  @Override
  public List<String> getDistinctCountryCodes() {
    return addressRepository.findDistinctCountryCodes();
  }

  @Override
  public Address getAddressById(UUID id) {
    Address returnAddress =
        addressMapper.toModel(addressRepository.findById(id.toString()).orElse(null));
    return returnAddress;
  }
}

