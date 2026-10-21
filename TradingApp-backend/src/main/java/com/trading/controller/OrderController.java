package com.trading.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.CoinEntity;
import com.trading.entity.OrderEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.OrderType;
import com.trading.models.request.CreateOrderRequest;
import com.trading.service.CoinService;
import com.trading.service.OrderService;
import com.trading.service.UserService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
	@Autowired
	private OrderService orderService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CoinService coinService;
	
//	@Autowired
//	private WalletTransactionService walletTransactionService;
	
	@PostMapping("/pay")
	public ResponseEntity<OrderEntity> payOrderPayment(@RequestHeader("Authorization") String jwt, @RequestBody CreateOrderRequest req) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		CoinEntity coin= coinService.findById(req.getCoinId());
		OrderEntity order= orderService.processOrder(coin, req.getQuantity(), req.getOrderType(), user);
		
		return ResponseEntity.ok(order);
	}
	
	
	@GetMapping("/{orderId}")
	public ResponseEntity<OrderEntity> getOrderById(@RequestHeader("Authorization") String jwt, @PathVariable Long orderId) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		
		OrderEntity order= orderService.getOrderById(orderId);
		if(order.getUser().getId().equals(user.getId())) {
			return ResponseEntity.ok(order);
		}else {
			throw new Exception("you don't have access");
		}
	}
	
	@GetMapping
	public ResponseEntity<List<OrderEntity>> getAllOrdersForUser(@RequestHeader("Authorization") String jwt, @RequestParam(required= false) OrderType order_type, @RequestParam(required= false) String asset_symbol) throws Exception{
		Long userId= userService.findUserProfileByJwt(jwt).getId();
		List<OrderEntity> userOrders= orderService.getAllOrdersOfUser(userId, order_type, asset_symbol);
		
		return ResponseEntity.ok(userOrders);
	}
	
}
