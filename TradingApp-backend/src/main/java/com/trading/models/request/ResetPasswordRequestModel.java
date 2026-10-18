package com.trading.models.request;

import lombok.Data;

@Data
public class ResetPasswordRequestModel {
	private String otp;
	private String password;
}
