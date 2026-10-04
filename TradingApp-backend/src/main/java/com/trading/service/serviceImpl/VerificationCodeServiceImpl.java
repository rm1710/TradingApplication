package com.trading.service.serviceImpl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.UserEntity;
import com.trading.entity.VerificationCodeEntity;
import com.trading.enums.VerificationType;
import com.trading.repository.VerificationCodeRepository;
import com.trading.utils.OtpUtils;

@Service
public class VerificationCodeServiceImpl {
	
	@Autowired
	private VerificationCodeRepository verificationCodeRepository;
	
	public VerificationCodeEntity sendVerificationCode(UserEntity user, VerificationType verificationType){
		VerificationCodeEntity verificationCode1 =new VerificationCodeEntity();
		verificationCode1.setOtp(OtpUtils.generateOTP());
		verificationCode1.setVerificationType(null);
		
		return verificationCodeRepository.save(verificationCode1);
	}
	
	VerificationCodeEntity getVerificationCode(Long id) throws Exception {
		Optional<VerificationCodeEntity> verificationCode= verificationCodeRepository.findById(id);
		if(verificationCode.isPresent()) {
			return verificationCode.get();
		}
		throw new Exception("verification code not found");
	}
	
	public VerificationCodeEntity getVerificationCodeByUser(Long userId) {
		return verificationCodeRepository.findByUserId(userId);
	}
	
	public void deleteVerificationCodeById(VerificationCodeEntity verificationCode) {
		verificationCodeRepository.delete(verificationCode);
	}
	
}
