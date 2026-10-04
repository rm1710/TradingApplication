package com.trading.service;

import com.trading.entity.TwoFactorOTPEntity;
import com.trading.entity.UserEntity;

public interface TwoFactorOtpService {

	TwoFactorOTPEntity createTwoFactorOTP(UserEntity user, String otp, String jwt);

	TwoFactorOTPEntity findByUserId(Long id);

	TwoFactorOTPEntity findById(String id);

	boolean verifyTwoFactorOtp(TwoFactorOTPEntity twoFactorOtp, String otp);

	void deleteTwoFactorOtp(TwoFactorOTPEntity twoFactorOtp);
}