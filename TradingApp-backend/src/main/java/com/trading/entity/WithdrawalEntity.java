package com.trading.entity;

import static jakarta.persistence.GenerationType.AUTO;

import java.time.LocalDateTime;

import com.trading.enums.WithdrawalStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="TA_WITHDRAWAL_ENTITY")
public class WithdrawalEntity {
	@Id
	@GeneratedValue(strategy= AUTO)
	private Long id;
	
	private WithdrawalStatus status;
	
	private Long amount;
	
	@ManyToOne
	private UserEntity user;
	
	private LocalDateTime date= LocalDateTime.now();
}
