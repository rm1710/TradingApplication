package com.trading.controller;

import static org.springframework.http.HttpStatus.ACCEPTED;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.OrderEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WalletEntity;
import com.trading.entity.WalletTransactionEntity;
import com.trading.service.OrderService;
import com.trading.service.UserService;
import com.trading.service.WalletService;

@RequestMapping
@RestController
public class WalletController {
	
	@Autowired
	private WalletService walletService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private OrderService orderService;
	
	
	@GetMapping("/api/wallet")
	public ResponseEntity<WalletEntity> getUserWallet(@RequestHeader("Authorization") String jwt) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		
		WalletEntity wallet = walletService.getUserWallet(user);
		
		return new ResponseEntity<>(wallet, ACCEPTED);
		
	}
	
	@PutMapping("/api/wallet/order/{orderId}/pay")
	public ResponseEntity<WalletEntity> walletToWalletTransfer(@RequestHeader("Authorization") String jwt, @PathVariable long walletId, @RequestBody WalletTransactionEntity walletTransactionReq ) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		
		OrderEntity order= orderService.getOrderById(orderId);
		
		
//		WalletEntity receiverWallet= walletService.findWalletById(walletId);
//		WalletEntity wallet= walletService.WalletToWalletTransfer(sendUser, receiverWallet, walletTransactionReq.getAmount());
		
		return new ResponseEntity<>(wallet, ACCEPTED);
	}
}
