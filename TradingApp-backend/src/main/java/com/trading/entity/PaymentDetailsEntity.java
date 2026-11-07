package com.trading.entity;

import static com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="TA_PAYMENT_DETAILS")
public class PaymentDetailsEntity {
	@Id
	@GeneratedValue(strategy= GenerationType.AUTO)
	private Long id;
	
	private String accountNumber;
	private String accountHolderName;
	private String ifscCode;
	private String bankName;
	
	@OneToOne
	@JsonProperty(access = WRITE_ONLY)
	private UserEntity user;
}
