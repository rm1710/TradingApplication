package com.trading.service.serviceImpl;

import static com.trading.enums.OrderType.BUY;

import java.math.BigDecimal;
import java.util.Optional;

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
	public WalletEntity getUserWallet(UserEntity user) {
		WalletEntity wallet = walletRepository.findByUserId(user.getId());
		if(wallet== null) {
			wallet= new WalletEntity();
			wallet.setUser(user);
		}
		return wallet;
	}

	@Override
	public WalletEntity addBalance(WalletEntity wallet, Long money) {
		BigDecimal balance= wallet.getBalance();
		BigDecimal newBalance= balance.add(BigDecimal.valueOf(money));
		
		wallet.setBalance(newBalance);
		return walletRepository.save(wallet);
	}

	@Override
	public WalletEntity findWalletById(Long id) throws Exception{
		Optional<WalletEntity> wallet= walletRepository.findById(id);
		if(wallet.isPresent()) {
			return wallet.get();
		}
		throw new Exception("wallet not found");
	}

	@Override
	public WalletEntity WalletToWalletTransfer(UserEntity sender, WalletEntity receiverWallet, Long amount) throws Exception {
		WalletEntity senderWallet= getUserWallet(sender);
		if(senderWallet.getBalance().compareTo(BigDecimal.valueOf(amount))<0) {
			throw new Exception("Insufficient balance...");
		}
		BigDecimal senderBalance= senderWallet.getBalance().subtract(BigDecimal.valueOf(amount));
		senderWallet.setBalance(senderBalance);
		walletRepository.save(senderWallet);
		
		BigDecimal receiverBalance= receiverWallet.getBalance().add(BigDecimal.valueOf(amount));
		receiverWallet.setBalance(receiverBalance);
		walletRepository.save(receiverWallet);
		return null;
	}

	@Override
	public WalletEntity payOrderPayment(OrderEntity order, UserEntity user) throws Exception{
		WalletEntity wallet= getUserWallet(user);
		
		if(order.getOrderType().equals(BUY)) {
			BigDecimal newBalance= wallet. getBalance().subtract(order.getPrice());
			
			if(newBalance.compareTo(order.getPrice())<0) {
				throw new Exception("Insufficient fund for this transaction");
			}
			
			wallet.setBalance(newBalance);
		}
		
		else {
			BigDecimal newBalance= wallet.getBalance().add(order.getPrice());
			wallet.setBalance(newBalance);
		}
		
		walletRepository.save(wallet);
		
		return wallet;
	}

}
