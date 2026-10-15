package com.trading.service.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.OrderEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WalletEntity;
import com.trading.repository.WalletRepository;
import com.trading.service.WalletService;

@Service
public class WalletServiceImpl implements WalletService {

	@Autowired
	private WalletRepository walletRepository;
	
	@Override
	public WalletEntity getUserWaller(UserEntity user) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public WalletEntity addBalance(WalletEntity wallet, Long money) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public WalletEntity findWalletById(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public WalletEntity WalletToWalletTransfer(UserEntity sender, WalletEntity receiverWallet, Long amount) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public WalletEntity payOrderPayment(OrderEntity order, UserEntity user) {
		// TODO Auto-generated method stub
		return null;
	}

}
