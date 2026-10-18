package com.trading.service;

import java.util.List;

import com.trading.entity.CoinEntity;
import com.trading.entity.OrderEntity;
import com.trading.entity.OrderItemEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.OrderType;

public interface OrderService {
	OrderEntity createOrder( UserEntity user, OrderItemEntity orderItem, OrderType orderType);
	
	OrderEntity getOrderById(Long orderid);
	
	List<OrderEntity> getAllOrdersOfUser(Long userId, OrderType orderType, String assetSymbol);
	
	OrderEntity processOrder(CoinEntity coin, double quantity, OrderType orderType, UserEntity user);
	
}
