package com.trading.models;

import lombok.Data;

@Data
public class ResetPasswordRequest {
	private String otp;
	private String password;
}
