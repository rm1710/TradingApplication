package com.trading.service;

import com.trading.entity.PaymentDetailsEntity;
import com.trading.entity.UserEntity;

public interface PaymentDetailsService {
	public PaymentDetailsEntity addPaymentDetails(String accountNumber, String accountHolderName,String ifscCode, String bankName, UserEntity user);
	
	public PaymentDetailsEntity getUsersPaymentDetails(UserEntity user);
}
