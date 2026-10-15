package com.trading.service;

import com.trading.entity.OrderEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WalletEntity;

public interface WalletService {
	
	
	WalletEntity getUserWaller(UserEntity user);
	
	WalletEntity addBalance(WalletEntity wallet, Long money);
	
	WalletEntity findWalletById(Long id);
	
	WalletEntity WalletToWalletTransfer(UserEntity sender, WalletEntity receiverWallet,Long amount);
	
	WalletEntity payOrderPayment(OrderEntity order, UserEntity user);
}
