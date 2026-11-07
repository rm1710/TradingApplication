package com.trading.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.http.HttpStatus.CREATED;

import com.trading.entity.PaymentDetailsEntity;
import com.trading.entity.UserEntity;
import com.trading.service.PaymentDetailsService;
import com.trading.service.UserService;

@RestController
@RequestMapping("/api")
public class PaymentDetailsController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private PaymentDetailsService paymentDetailsService;

	@PostMapping("/payment-details")
	public ResponseEntity<PaymentDetailsEntity> addPaymentDetails(@RequestHeader("Authorization") String jwt, @RequestBody PaymentDetailsEntity paymentDetailsRequest) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		
		PaymentDetailsEntity paymentDetails= paymentDetailsService.addPaymentDetails(paymentDetailsRequest.getAccountNumber(),paymentDetailsRequest.getAccountHolderName(),paymentDetailsRequest.getIfscCode(), paymentDetailsRequest.getBankName(),user);
		
		return new ResponseEntity<>(paymentDetails,CREATED);
	}
	
	@GetMapping("/payment-details")
	public ResponseEntity<PaymentDetailsEntity> getUsersPaymentDetails(@RequestHeader("Authorization")String jwt) throws Exception{
		UserEntity user = userService.findUserProfileByJwt(jwt);
		
		PaymentDetailsEntity paymentDetails= paymentDetailsService.getUsersPaymentDetails(user);
		
		return new ResponseEntity<>(paymentDetails, CREATED);
	}
	
}
