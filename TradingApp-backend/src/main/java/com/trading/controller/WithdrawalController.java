package com.trading.controller;

import static com.trading.enums.WalletTransactionType.WITHDRAWAL;
import static org.springframework.http.HttpStatus.OK;

import java.util.List;

import org.apache.catalina.User;
import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.UserEntity;
import com.trading.entity.WalletEntity;
import com.trading.entity.WithdrawalEntity;
import com.trading.service.UserService;
import com.trading.service.WalletService;
import com.trading.service.WithdrawalService;

@RestController
public class WithdrawalController {
	@Autowired
	private WithdrawalService withdrawalService;

	@Autowired
	private WalletService walletService;

	@Autowired
	private UserService userService;

//	@Autowired
//	private WalletTransactionService walletTransactionService;

	@PostMapping("/api/withdrawal/{amount}")
	public ResponseEntity<?> withdrawalRequest(@PathVariable Long amount, @RequestHeader("Authorization") String jwt)
			throws Exception {
		UserEntity user = userService.findUserProfileByJwt(jwt);
		WalletEntity userWalletEntity = walletService.getUserWallet(user);

		WithdrawalEntity withdrawal = withdrawalService.requestWithdrawal(amount, user);
		walletService.addBalance(userWalletEntity, -withdrawal.getAmount());

//		walletTransaction walletTransaction =walletTransactionService.createTransaction(userWallet, WITHDRAWAL, null, "bank Account withdrawal", withdrawal.getAmount());
		return new ResponseEntity<>(withdrawal, OK);
	}

	@PatchMapping("/api/admin/withdrawal/{id}/proceed/{accept}")
	public ResponseEntity<?> proceedWithdrawal(@PathVariable Long id, @PathVariable boolean accept,
			@RequestHeader("Authorization") String jwt) throws Exception {
		UserEntity user = userService.findUserProfileByJwt(jwt);
		WithdrawalEntity withdrawal = withdrawalService.proceedWithWithdrawal(id, accept);

		WalletEntity userWallet = walletService.getUserWallet(user);
		if (!accept) {
			walletService.addBalance(userWallet, withdrawal.getAmount());
		}
		return new ResponseEntity<>(withdrawal, OK);
	}

	@GetMapping("/api/withdrawal")
	public ResponseEntity<List<WithdrawalEntity>> getWithdrawalHistory(@RequestHeader("Authorization") String jwt)
			throws Exception {
		UserEntity user = userService.findUserProfileByJwt(jwt);
		List<WithdrawalEntity> withdrawal = withdrawalService.getUserWithdrawalHistory(user);
		return new ResponseEntity<>(withdrawal, OK);
	}
	
	@GetMapping("/api/admin/withdrawal")
	public ResponseEntity<List<WithdrawalEntity>> getAllWithdrawalRequest(@RequestHeader("Authorization") String jwt) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		List<WithdrawalEntity> withdrawal= withdrawalService.getAllWithdrawalRequest();
		return new ResponseEntity<>(withdrawal, OK);
	}

}
