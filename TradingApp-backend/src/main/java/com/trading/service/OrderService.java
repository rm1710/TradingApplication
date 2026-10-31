package com.trading.service;

import java.math.BigDecimal;
import java.util.List;

import com.trading.entity.CoinEntity;
import com.trading.entity.OrderEntity;
import com.trading.entity.OrderItemEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.OrderType;

public interface OrderService {
	OrderEntity createOrder( UserEntity user, OrderItemEntity orderItem, OrderType orderType);
	
	OrderEntity getOrderById(Long orderid) throws Exception;
	
	List<OrderEntity> getAllOrdersOfUser(Long userId, OrderType orderType, String assetSymbol);
	
	OrderItemEntity createOrderItem(CoinEntity coin, double quantity, BigDecimal buyPrice, BigDecimal sellPrice);
	
	OrderEntity buyAsset(CoinEntity coin, double quantity, UserEntity user ) throws Exception;
	
	OrderEntity sellAsset(CoinEntity coin, double quantity, UserEntity user ) throws Exception;
	
	OrderEntity processOrder(CoinEntity coin, double quantity, OrderType orderType, UserEntity user) throws Exception;
	
}
