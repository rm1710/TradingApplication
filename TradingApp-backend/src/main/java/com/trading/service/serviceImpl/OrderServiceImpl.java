package com.trading.service.serviceImpl;

import java.util.List;

import com.trading.entity.CoinEntity;
import com.trading.entity.OrderEntity;
import com.trading.entity.OrderItemEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.OrderType;
import com.trading.service.OrderService;

public class OrderServiceImpl implements OrderService{

	@Override
	public OrderEntity createOrder(UserEntity user, OrderItemEntity orderItem, OrderType orderType) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public OrderEntity getOrderById(Long orderid) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<OrderEntity> getAllOrdersOfUser(Long userId, OrderType orderType, String assetSymbol) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public OrderEntity processOrder(CoinEntity coin, double quantity, OrderType orderType, UserEntity user) {
		// TODO Auto-generated method stub
		return null;
	}

}
