package com.trading.entity;



import com.trading.enums.PaymentMethod;
import com.trading.enums.PaymentOrderStatus;

import static jakarta.persistence.GenerationType.AUTO;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity
public class PaymentOrderEntity {
	@Id
	@GeneratedValue(strategy = AUTO)
	private Long id;
	
	private Long amount;
	
	private PaymentOrderStatus status;
	
	private PaymentMethod paymentMethod;
	
	@ManyToOne
	private UserEntity user;
}
