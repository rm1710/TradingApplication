package com.trading.service;

import com.trading.entity.UserEntity;
import com.trading.enums.VerificationType;

public interface UserService {

	UserEntity findUserProfileByJwt(String jwt) throws Exception;

	UserEntity findUserByEmail(String email) throws Exception;

	UserEntity findUserById(Long userId) throws Exception;

	UserEntity enableTwoFactorAuthentication(VerificationType verificationType, String sendTo, UserEntity user);

	UserEntity updatePassword(UserEntity user, String newPassword);
}