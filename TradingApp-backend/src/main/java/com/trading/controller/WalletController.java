package com.trading.controller;

import static org.springframework.http.HttpStatus.ACCEPTED;

import java.net.http.HttpClient;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.OrderEntity;
import com.trading.entity.PaymentOrderEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WalletEntity;
import com.trading.entity.WalletTransactionEntity;
import com.trading.enums.WalletTransactionType;
import com.trading.models.response.PaymentResponse;
import com.trading.service.OrderService;
import com.trading.service.PaymentService;
import com.trading.service.UserService;
import com.trading.service.WalletService;
//import com.trading.service.WalletTransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;
    private final UserService userService;
    private final PaymentService paymentService;
//    private final WalletTransactionService walletTransactionService;
    private final OrderService orderService;


    @GetMapping
    public ResponseEntity<WalletEntity> getUserWallet(@RequestHeader("Authorization") String jwt) throws Exception {

        UserEntity user = userService.findUserProfileByJwt(jwt);

        WalletEntity wallet = walletService.getUserWallet(user);

        return ResponseEntity.ok(wallet);
    }


	/*
	 * @GetMapping("/transactions") public
	 * ResponseEntity<List<WalletTransactionEntity>>
	 * getWalletTransaction(@RequestHeader("Authorization") String jwt) throws
	 * Exception {
	 * 
	 * UserEntity user = userService.findUserProfileByJwt(jwt);
	 * 
	 * WalletEntity wallet = walletService.getUserWallet(user);
	 * 
	 * List<WalletTransactionEntity> transactions =
	 * walletTransactionService.getTransactions(wallet, null);
	 * 
	 * return ResponseEntity.ok(transactions); }
	 */


    @PutMapping("/deposit/amount/{amount}")
    public ResponseEntity<PaymentResponse> depositMoney( @RequestHeader("Authorization") String jwt, @PathVariable Long amount) throws Exception {

        UserEntity user = userService.findUserProfileByJwt(jwt);

        WalletEntity wallet = walletService.getUserWallet(user);

        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Invalid deposit amount");
        }

        walletService.addBalance(wallet, amount);

        PaymentResponse response = new PaymentResponse();
        response.setPayment_url("Deposit successful");

        return ResponseEntity.ok(response);
    }


    @PutMapping("/deposit")
    public ResponseEntity<WalletEntity> addBalanceToWallet( @RequestHeader("Authorization") String jwt, @RequestParam("order_id") Long orderId, @RequestParam("payment_id") String paymentId) throws Exception {

        UserEntity user = userService.findUserProfileByJwt(jwt);

        WalletEntity wallet = walletService.getUserWallet(user);

        PaymentOrderEntity order = paymentService.getpaymentOrderById(orderId);

        if (!order.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Payment order does not belong to this user");
        }

        if (paymentService.ProceedPaymentOrder(order, paymentId)) {
            wallet = walletService.addBalance(wallet, order.getAmount());
        }

        return new ResponseEntity<>(wallet, ACCEPTED);
    }


    @PutMapping("/{walletId}/transfer")
    public ResponseEntity<WalletEntity> walletToWalletTransfer( @RequestHeader("Authorization") String jwt, @PathVariable Long walletId, @RequestBody WalletTransactionEntity req) throws Exception {

        UserEntity senderUser = userService.findUserProfileByJwt(jwt);

        WalletEntity receiverWallet = walletService.findWalletById(walletId);

        WalletEntity wallet = walletService.WalletToWalletTransfer( senderUser, receiverWallet, req.getAmount());

//        walletTransactionService.createTransaction( wallet, WalletTransactionType.WALLET_TRANSFER, receiverWallet.getId().toString(), req.getPurpose(), -req.getAmount() );

        return ResponseEntity.ok(wallet);
    }


    @PutMapping("/order/{orderId}/pay")
    public ResponseEntity<WalletEntity> payOrderPayment( @PathVariable Long orderId, @RequestHeader("Authorization") String jwt) throws Exception {

        UserEntity user = userService.findUserProfileByJwt(jwt);

        OrderEntity order = orderService.getOrderById(orderId);

        WalletEntity wallet = walletService.payOrderPayment(order, user);
        
        return new ResponseEntity<>(wallet, ACCEPTED);
    }
}