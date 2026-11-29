package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.PaymentOrderEntity;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrderEntity, Long> {

}
