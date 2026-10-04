package com.trading.service.serviceImpl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.ForgotPasswordTokenEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.VerificationType;
import com.trading.repository.ForgotPasswordRepository;
import com.trading.service.ForgotPasswordService;

@Service
public class ForgotPasswordServiceImpl implements ForgotPasswordService {

	@Autowired
	private ForgotPasswordRepository forgotPasswordRepository;

	@Override
	public ForgotPasswordTokenEntity createToken(UserEntity user, String id, String otp,
			VerificationType verificationType, String sendTo) {

		ForgotPasswordTokenEntity token = new ForgotPasswordTokenEntity();

		token.setUser(user);
		token.setSendTo(sendTo);
		token.setVerificationType(verificationType);
		token.setOtp(otp);
		token.setId(id);

		return forgotPasswordRepository.save(token);
	}

	@Override
	public ForgotPasswordTokenEntity findById(String Id) {

		Optional<ForgotPasswordTokenEntity> token = forgotPasswordRepository.findById(Id);

		return token.orElse(null);
	}

	@Override
	public ForgotPasswordTokenEntity findByUser(String userId) {

		return forgotPasswordRepository.findByUserId(userId);
	}

	@Override
	public void deleteToken(ForgotPasswordTokenEntity token) {

		forgotPasswordRepository.delete(token);
	}
}