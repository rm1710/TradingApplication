package com.trading.models.response;

import lombok.Data;

@Data
public class AuthResponseModel {
	private String jwt;
	private boolean status;
	private String message;
	private boolean isTwoFactorAuthEnabled;
	private String session;
}
