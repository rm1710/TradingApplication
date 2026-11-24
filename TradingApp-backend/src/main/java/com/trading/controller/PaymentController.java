package com.trading.controller;

import static com.trading.enums.PaymentMethod.RAZORPAY;
import static org.springframework.http.HttpStatus.CREATED;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.PaymentOrderEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.PaymentMethod;
import com.trading.models.response.PaymentResponse;
import com.trading.service.PaymentService;
import com.trading.service.UserService;

@RestController
@RequestMapping("/api")
public class PaymentController {
	@Autowired
	private UserService userService;
	
	@Autowired
	private PaymentService paymentService;
	
	
	@PostMapping("/api/payment/{paymentMethod}/amount/{amount}")
	public ResponseEntity<PaymentResponse> paymentHandler(@PathVariable PaymentMethod paymentMethod, @PathVariable Long amount, @RequestHeader("Authorizaition") String jwt) throws Exception {
		UserEntity user = userService.findUserProfileByJwt(jwt);
		PaymentResponse paymentResponse;
		PaymentOrderEntity order= paymentService.createOrder(user, amount, paymentMethod);
		if(paymentMethod.equals(RAZORPAY)) {
			paymentResponse= paymentService.createRazorpayPaymentLink(user, amount);
		}else {
			paymentResponse= paymentService.createStripePaymentLink(user, amount, order.getId());
		}
		
		return new ResponseEntity<>(paymentResponse, CREATED);
	}
}
