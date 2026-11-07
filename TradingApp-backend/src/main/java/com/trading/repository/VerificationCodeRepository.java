package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.VerificationCodeEntity;

public interface VerificationCodeRepository extends JpaRepository<VerificationCodeEntity, Long>{
	public VerificationCodeEntity findByUserId(Long userId);
}
