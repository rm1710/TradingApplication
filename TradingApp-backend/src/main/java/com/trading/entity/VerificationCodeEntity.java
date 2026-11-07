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
@Table(name = "TA_VERIFICATION_CODE")
public class VerificationCodeEntity {
	@Id
	@GeneratedValue(strategy = AUTO)
	private Long id;
	
	private String otp;
	
	@OneToOne
	private UserEntity user;
	
	private String email;
	
	private String mobile;
	
	private VerificationType verificationType;
	
}