package com.trading.service;

import com.trading.entity.UserEntity;
import com.trading.models.AuthResponseModel;

public interface AuthUserService {

    AuthResponseModel register(UserEntity user) throws Exception;

    AuthResponseModel signin(UserEntity user);

    AuthResponseModel verifyOTP(String otp, String id) throws Exception;
}