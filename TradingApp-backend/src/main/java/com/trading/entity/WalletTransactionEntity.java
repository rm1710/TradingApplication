package com.trading.entity;

import static jakarta.persistence.GenerationType.AUTO;

import java.time.LocalDate;

import com.trading.enums.WalletTransactionType;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name= "TA_WALLET_TRANSACTIONS")
public class WalletTransactionEntity {
	
	@Id
	@GeneratedValue(strategy= AUTO)
	private Long id;
	
	@ManyToOne
	private WalletEntity wallet;
	
	private WalletTransactionType type;
	
	private LocalDate date;
	
	private String transferId;
	
	private Long amount;
	
	
}
