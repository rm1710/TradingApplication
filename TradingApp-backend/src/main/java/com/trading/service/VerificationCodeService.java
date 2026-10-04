package com.trading.service;

import com.trading.entity.UserEntity;
import com.trading.entity.VerificationCodeEntity;
import com.trading.enums.VerificationType;

public interface VerificationCodeService {

	VerificationCodeEntity sendVerificationCode(UserEntity user, VerificationType verificationType);

	VerificationCodeEntity getVerificationCode(Long id) throws Exception;

	VerificationCodeEntity getVerificationCodeByUser(Long userId);

	void deleteVerificationCodeById(VerificationCodeEntity verificationCode);
}