package com.trading.service.serviceImpl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.UserEntity;
import com.trading.enums.VerificationType;
import com.trading.models.TwoFactorAuthModel;
import com.trading.repository.UserRepository;
import com.trading.security.JwtProvider;
import com.trading.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JwtProvider jwtProvider;

	@Override
	public UserEntity findUserProfileByJwt(String jwt) throws Exception {

		String email = jwtProvider.getEmailFromToken(jwt);

		UserEntity user = userRepository.findByEmail(email);

		if (user == null) {
			throw new Exception("user not found");
		}

		return user;
	}

	@Override
	public UserEntity findUserByEmail(String email) throws Exception {

		UserEntity user = userRepository.findByEmail(email);

		if (user == null) {
			throw new Exception("user not found");
		}

		return user;
	}

	@Override
	public UserEntity findUserById(Long userId) throws Exception {

		Optional<UserEntity> user = userRepository.findById(userId);

		if (user.isEmpty()) {
			throw new Exception("user not found");
		}

		return user.get();
	}

	@Override
	public UserEntity enableTwoFactorAuthentication(VerificationType verificationType, String sendTo, UserEntity user) {

		TwoFactorAuthModel twoFactorAuth = new TwoFactorAuthModel();

		twoFactorAuth.setEnabled(true);

		twoFactorAuth.setSendTo(verificationType);

		user.setTwoFactorAuth(twoFactorAuth);

		return userRepository.save(user);
	}

	@Override
	public UserEntity updatePassword(UserEntity user, String newPassword) {

		user.setPassword(newPassword);

		return userRepository.save(user);
	}
}