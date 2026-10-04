package com.trading.service;

public interface EmailService {

	void sendVerificationOtpEmail(String email, String otp);
}