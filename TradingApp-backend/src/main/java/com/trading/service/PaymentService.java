package com.trading.service;

import com.razorpay.RazorpayException;
import com.trading.entity.PaymentOrderEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.PaymentMethod;
import com.trading.models.response.PaymentResponse;

public interface PaymentService {
	PaymentOrderEntity createOrder(UserEntity user, Long amount, PaymentMethod paymentMethod);
	
	PaymentOrderEntity getpaymentOrderById(Long id) throws Exception;
	
	Boolean ProceedPaymentOrder(PaymentOrderEntity paymentOrder, String paymentId) throws Exception;
	
	PaymentResponse createRazorpayPaymentLink(UserEntity user , Long amount) throws Exception;
	
	PaymentResponse createStripePaymentLink(UserEntity user, Long amount, Long orderId);
}
