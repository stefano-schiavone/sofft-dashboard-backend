package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAddressService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AddressService implements IAddressService {

    private final AddressRepository addressRepository;

    @Override
    public List<Address> getAllAddresses() {
        return addressRepository.findAll();
    }

    @Override
    public List<String> getDistinctCountryCodes() {
        return addressRepository.findDistinctCountryCodes();
    }

    @Override
    public Address getAddressById(UUID id) {
        Address returnAddress = addressRepository.findById(id.toString()).orElse(null);
        return returnAddress;
    }    
}