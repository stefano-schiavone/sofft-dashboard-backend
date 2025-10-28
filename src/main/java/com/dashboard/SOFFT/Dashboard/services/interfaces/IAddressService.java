package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.model.Address;

import java.util.List;
import java.util.UUID;

public interface IAddressService {
    List<Address> getAllAddresses();                
    List<String> getDistinctCountryCodes();         
    Address getAddressById(UUID uuid);             
}