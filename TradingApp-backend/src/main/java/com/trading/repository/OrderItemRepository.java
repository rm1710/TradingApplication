package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.OrderItemEntity;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Integer> {
	
}
