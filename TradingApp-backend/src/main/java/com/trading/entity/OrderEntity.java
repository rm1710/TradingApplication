package com.trading.entity;


import static jakarta.persistence.GenerationType.AUTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;


import com.trading.enums.OrderStatus;
import com.trading.enums.OrderType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name="TA_ORDERS_DTLS")
@Data
public class OrderEntity {
	@Id
	@GeneratedValue(strategy=AUTO)
	private Long id;
	
	@ManyToOne
	private UserEntity user;
	
	@Column(nullable= false)
	private OrderType orderType;
	
	private BigDecimal price;
	
	private LocalDateTime timeStamp= LocalDateTime.now();
	
	@Column(nullable= false)
	private OrderStatus status;
	
	@OneToOne(mappedBy="order", cascade= CascadeType.ALL)
	private OrderItemEntity orderItem;
	
	
}
