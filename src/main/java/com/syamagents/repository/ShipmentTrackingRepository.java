package com.syamagents.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.syamagents.model.ShipmentTracking;

import java.util.Optional;

public interface ShipmentTrackingRepository
        extends JpaRepository<com.syamagents.model.ShipmentTracking, Long> {

    Optional<ShipmentTracking> findByOrderId(String orderId);
}