package com.trading.models.request;

import com.trading.enums.OrderType;

import lombok.Data;

@Data
public class CreateOrderRequest {
	private String coinId;
	private double quantity;
	private OrderType orderType;
}
