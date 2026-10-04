package com.trading.service;

import com.trading.entity.UserEntity;
import com.trading.models.AuthResponse;

public interface AuthUserService {

    AuthResponse register(UserEntity user) throws Exception;

    AuthResponse signin(UserEntity user);

    AuthResponse verifyOTP(String otp, String id) throws Exception;
}