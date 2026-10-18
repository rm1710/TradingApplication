package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.OrderEntity;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
	OrderEntity findByUserId(Long UserId);
}
