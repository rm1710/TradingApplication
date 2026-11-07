package com.trading.entity;

import static jakarta.persistence.GenerationType.AUTO;

import com.trading.enums.VerificationType;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "TA_FORGOT_PASSWORD")
public class ForgotPasswordTokenEntity {
	@Id
	@GeneratedValue(strategy= AUTO)
	private String id;
	
	@OneToOne
	private UserEntity user;
	
	private String otp;
	
	private VerificationType verificationType;
	
	private String sendTo;
}
