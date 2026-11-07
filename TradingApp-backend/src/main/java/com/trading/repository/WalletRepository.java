package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trading.entity.WalletEntity;

@Repository
public interface WalletRepository extends JpaRepository<WalletEntity, Long> {
	WalletEntity findByUserId(Long userid);
	
}
