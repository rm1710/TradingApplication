package com.trading.entity;

import org.hibernate.annotations.ManyToAny;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="TA_ORDER_ITEM_DTLS")
public class OrderItemEntity {
	
	@Id
	@GeneratedValue
	private Long id;
	
	private double quantity;
	
	@ManyToOne
	private CoinEntity coin;
	
	private double buyPrice;
	
	private double sellPrice;
	
	@JsonIgnore
	@OneToOne
	private OrderEntity order;
}
