package com.trading.entity;

import static jakarta.persistence.GenerationType.AUTO;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name="TA_WALLET_DTLS")
@Data
public class WalletEntity {
	
	@Id
	@GeneratedValue(strategy= AUTO)
	private Long id;
	
	
	@OneToOne
	private UserEntity user;
	
	
	private BigDecimal balance;
	
}
