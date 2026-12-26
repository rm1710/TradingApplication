package com.trading.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.trading.enums.PaymentMethod.RAZORPAY;
import static com.trading.enums.PaymentMethod.PAYU;
import static org.springframework.http.HttpStatus.CREATED;

import lombok.RequiredArgsConstructor;

import com.trading.entity.PaymentOrderEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.PaymentMethod;
import com.trading.models.response.PaymentResponse;
import com.trading.service.PaymentService;
import com.trading.service.UserService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaymentController {

    private final UserService userService;
    private final PaymentService paymentService;

    @PostMapping("/payment/{paymentMethod}/amount/{amount}")
    public ResponseEntity<PaymentResponse> paymentHandler( @PathVariable PaymentMethod paymentMethod, @PathVariable Long amount, @RequestHeader("Authorization") String jwt) throws Exception {
    	
        UserEntity user = userService.findUserProfileByJwt(jwt);
        PaymentOrderEntity order = paymentService.createOrder(user, amount, paymentMethod);
        PaymentResponse paymentResponse;
        if (paymentMethod == RAZORPAY) {
            paymentResponse = paymentService.createRazorpayPaymentLink(user, amount);
        } else if (paymentMethod == PAYU) {
            paymentResponse = paymentService.createPayUPaymentLink( user, amount, order.getId());
        } else {
            throw new IllegalArgumentException("Unsupported payment method");
        }
        
        return new ResponseEntity<>(paymentResponse, CREATED);
    }
}