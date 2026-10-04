package com.trading.service;

import com.trading.entity.ForgotPasswordTokenEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.VerificationType;

public interface ForgotPasswordService {

	ForgotPasswordTokenEntity createToken(UserEntity user, String id, String otp, VerificationType verificationType,
			String sendTo);

	ForgotPasswordTokenEntity findById(String Id);

	ForgotPasswordTokenEntity findByUser(String userId);

	void deleteToken(ForgotPasswordTokenEntity token);
}