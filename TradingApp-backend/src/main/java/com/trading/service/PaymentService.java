package com.trading.service;

import com.trading.entity.PaymentOrderEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.PaymentMethod;
import com.trading.models.response.PaymentResponse;

public interface PaymentService {
	PaymentOrderEntity createOrder(UserEntity user, Long amount, PaymentMethod paymentMethod);
	
	PaymentOrderEntity getpaymentOrderById(Long id);
	
	Boolean ProceedPaymentOrder(PaymentOrderEntity paymentOrder, String paymentId);
	
	PaymentResponse createRazorpayPaymentLink(UserEntity user , Long amount);
}
