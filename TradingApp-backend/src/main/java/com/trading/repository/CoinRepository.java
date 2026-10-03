package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.CoinEntity;

public interface CoinRepository extends JpaRepository<CoinEntity, String> {
	
}
