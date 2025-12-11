package com.dashboard.SOFFT.Dashboard.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.repository.DeliveryRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IDeliveryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryService implements IDeliveryService {

    private final DeliveryRepository deliveryRepository;

    @Override
    public List<String> getAllIncoterms() {
        return deliveryRepository.findAllIncoterms();
    }
}
