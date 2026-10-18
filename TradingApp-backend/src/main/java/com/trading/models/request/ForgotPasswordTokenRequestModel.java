package com.trading.models.request;

import com.trading.enums.VerificationType;

import lombok.Data;

@Data
public class ForgotPasswordTokenRequestModel {
	private String sendTo;
	private VerificationType verificationType;
}
