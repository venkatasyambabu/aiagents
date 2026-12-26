package com.syamagents.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.syamagents.model.OrderEntity;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    Optional<OrderEntity> findByOrderId(String orderId);
}