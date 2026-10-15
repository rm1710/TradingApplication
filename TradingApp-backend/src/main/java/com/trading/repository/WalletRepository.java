package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.WalletEntity;

public interface WalletRepository extends JpaRepository<WalletEntity, Long> {
	WalletEntity findByUserId(Long userid);
	
}
