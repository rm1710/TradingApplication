package com.trading.models;

import lombok.Data;

@Data
public class ResetPasswordRequestModel {
	private String otp;
	private String password;
}
