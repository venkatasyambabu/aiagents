package com.syamagents.service;

import org.springframework.stereotype.Service;

import com.syamagents.model.ShipmentTracking;
import com.syamagents.repository.ShipmentTrackingRepository;

@Service
public class ShippingService {

    private final ShipmentTrackingRepository repository;

    public ShippingService(ShipmentTrackingRepository repository) {
        this.repository = repository;
    }

    public ShipmentTracking getTracking(String orderId) {

        return repository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Shipment tracking not found for order: " + orderId
                        )
                );
    }


}