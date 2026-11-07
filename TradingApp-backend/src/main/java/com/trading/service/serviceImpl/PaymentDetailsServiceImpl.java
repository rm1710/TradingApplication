package com.trading.service.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.PaymentDetailsEntity;
import com.trading.entity.UserEntity;
import com.trading.repository.PaymentDetailsRepository;
import com.trading.service.PaymentDetailsService;

@Service
public class PaymentDetailsServiceImpl implements PaymentDetailsService{
	
	@Autowired
	private PaymentDetailsRepository paymentDetailsRepository;
	
	
	
	@Override
	public PaymentDetailsEntity addPaymentDetails(String accountNumber, String accountHolderName, String ifscCode,
			String bankName, UserEntity user) {
		PaymentDetailsEntity paymentDetails= new PaymentDetailsEntity();
		paymentDetails.setAccountNumber(accountNumber);
		paymentDetails.setAccountHolderName(accountHolderName);
		paymentDetails.setIfscCode(ifscCode);
		paymentDetails.setBankName(bankName);
		paymentDetails.setUser(user);
		return paymentDetailsRepository.save(paymentDetails);
	}

	@Override
	public PaymentDetailsEntity getUsersPaymentDetails(UserEntity user) {
		
		return paymentDetailsRepository.findByUserId(user.getId());
	}

}
