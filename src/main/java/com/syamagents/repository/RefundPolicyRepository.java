package com.syamagents.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.syamagents.model.RefundPolicy;

import java.util.Optional;

public interface RefundPolicyRepository
        extends JpaRepository<com.syamagents.model.RefundPolicy, Long> {

    Optional<RefundPolicy> findByOrderStatus(
            String orderStatus
    );
}