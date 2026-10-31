package com.trading.entity;

import static jakarta.persistence.GenerationType.AUTO;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name= "TA_ASSETS_DTLS")
public class AssetEntity {
	
	@Id
	@GeneratedValue(strategy= AUTO)
	private Long id;
	
	private double quantity;
	
	private BigDecimal buyPrice;
	
	@ManyToOne
	private CoinEntity coin;
	
	@ManyToOne
	private UserEntity user;
	 
}
