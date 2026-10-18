package com.trading.service.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.trading.entity.TwoFactorOTPEntity;
import com.trading.entity.UserEntity;
import com.trading.exceptions.EmailAlreadyExistsException;
import com.trading.models.response.AuthResponseModel;
import com.trading.repository.UserRepository;
import com.trading.security.JwtProvider;
import com.trading.service.AuthService;
import com.trading.service.AuthUserService;
import com.trading.service.EmailService;
import com.trading.service.TwoFactorOtpService;
import com.trading.utils.OtpUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthUserServiceImpl implements AuthUserService {
	
	@Autowired
	private final UserRepository userRepository;
	
	@Autowired
	private final PasswordEncoder passwordEncoder;
	
	@Autowired
	private final AuthService authService;
	
	@Autowired
	private final TwoFactorOtpService twoFactorOtpService;
	
	@Autowired
	private final EmailService emailService;

	@Override
	public AuthResponseModel register(UserEntity user) throws Exception {

		UserEntity existingUser = userRepository.findByEmail(user.getEmail());

		if (existingUser != null) {
		    throw new EmailAlreadyExistsException("Email already exists");
		}

		String rawPassword = user.getPassword();

		user.setPassword(passwordEncoder.encode(rawPassword));

		userRepository.save(user);

		Authentication authentication = authService.authenticate(user.getEmail(), rawPassword);

		SecurityContextHolder.getContext().setAuthentication(authentication);

		String jwt = JwtProvider.generateToken(authentication);

		AuthResponseModel response = new AuthResponseModel();
		response.setJwt(jwt);
		response.setStatus(true);
		response.setMessage("Registration Successful");

		return response;
	}

	@Override
	public AuthResponseModel signin(UserEntity user) {

		Authentication authentication = authService.authenticate(user.getEmail(), user.getPassword());

		SecurityContextHolder.getContext().setAuthentication(authentication);

		String jwt = JwtProvider.generateToken(authentication);

		UserEntity authUser = userRepository.findByEmail(user.getEmail());

		if (authUser.getTwoFactorAuth().isEnabled()) {

			AuthResponseModel res = new AuthResponseModel();

			res.setMessage("Two factor auth is enabled");
			res.setTwoFactorAuthEnabled(true);

			String otp = OtpUtils.generateOTP();

			TwoFactorOTPEntity oldTwoFactorOTP = twoFactorOtpService.findByUserId(authUser.getId());

			if (oldTwoFactorOTP != null) {
				twoFactorOtpService.deleteTwoFactorOtp(oldTwoFactorOTP);
			}

			TwoFactorOTPEntity newTwoFactorOTP = twoFactorOtpService.createTwoFactorOTP(authUser, otp, jwt);

			emailService.sendVerificationOtpEmail(user.getEmail(), otp);

			res.setSession(newTwoFactorOTP.getId());

			return res;
		}

		AuthResponseModel response = new AuthResponseModel();

		response.setJwt(jwt);
		response.setStatus(true);
		response.setMessage("Login Successful");

		return response;
	}

	@Override
	public AuthResponseModel verifyOTP(String otp, String id) throws Exception {

		TwoFactorOTPEntity twoFactorOTP = twoFactorOtpService.findById(id);

		if (twoFactorOTP != null && twoFactorOtpService.verifyTwoFactorOtp(twoFactorOTP, otp)) {

			AuthResponseModel res = new AuthResponseModel();

			res.setMessage("Two factor authentication verified");

			res.setTwoFactorAuthEnabled(true);
			res.setJwt(twoFactorOTP.getJwt());

			return res;
		}

		throw new Exception("Invalid OTP");
	}
}