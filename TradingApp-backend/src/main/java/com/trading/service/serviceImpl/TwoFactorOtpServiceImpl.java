package com.trading.service.serviceImpl;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.TwoFactorOTPEntity;
import com.trading.entity.UserEntity;
import com.trading.repository.TwoFactoryOtpRepository;
import com.trading.service.TwoFactorOtpService;

@Service
public class TwoFactorOtpServiceImpl implements TwoFactorOtpService {

	@Autowired
	public TwoFactoryOtpRepository twoFactorOtpRepository;

	@Override
	public TwoFactorOTPEntity createTwoFactorOTP(UserEntity user, String otp, String jwt) {

		UUID uuid = UUID.randomUUID();

		String id = uuid.toString();

		TwoFactorOTPEntity twoFactorOTP = new TwoFactorOTPEntity();

		twoFactorOTP.setOtp(otp);
		twoFactorOTP.setJwt(jwt);
		twoFactorOTP.setId(id);
		twoFactorOTP.setUser(user);

		return twoFactorOtpRepository.save(twoFactorOTP);
	}

	@Override
	public TwoFactorOTPEntity findByUserId(Long id) {

		return twoFactorOtpRepository.findByUserId(id);
	}

	@Override
	public TwoFactorOTPEntity findById(String id) {

		Optional<TwoFactorOTPEntity> otp = twoFactorOtpRepository.findById(id);

		return otp.orElse(null);
	}

	@Override
	public boolean verifyTwoFactorOtp(TwoFactorOTPEntity twoFactorOtp, String otp) {

		return twoFactorOtp.getOtp().equals(otp);
	}

	@Override
	public void deleteTwoFactorOtp(TwoFactorOTPEntity twoFactorOtp) {

		twoFactorOtpRepository.delete(twoFactorOtp);
	}
}