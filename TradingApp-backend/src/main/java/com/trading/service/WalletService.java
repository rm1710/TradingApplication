package com.trading.service;

import com.trading.entity.OrderEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WalletEntity;

public interface WalletService {
	
	
	WalletEntity getUserWallet(UserEntity user);
	
	WalletEntity addBalance(WalletEntity wallet, Long money);
	
	WalletEntity findWalletById(Long id) throws Exception;
	
	WalletEntity WalletToWalletTransfer(UserEntity sender, WalletEntity receiverWallet,Long amount) throws Exception;
	
	WalletEntity payOrderPayment(OrderEntity order, UserEntity user) throws Exception;
}
