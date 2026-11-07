package com.trading.entity;

import static jakarta.persistence.GenerationType.AUTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.trading.enums.UserRole;
import com.trading.models.TwoFactorAuthModel;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="TA_USERS")
public class UserEntity {
	@Id
	@GeneratedValue(strategy= AUTO)
	private Long id;
	
	private String fullName;
	private String email;
	
	@JsonProperty(access= JsonProperty.Access.WRITE_ONLY)
	private String password;
	
	
	@Embedded
	private TwoFactorAuthModel twoFactorAuth= new TwoFactorAuthModel();
	
	
	private UserRole role=UserRole.ROLE_CUSTOMER;
}
