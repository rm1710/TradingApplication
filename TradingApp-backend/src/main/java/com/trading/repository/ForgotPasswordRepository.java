package com.trading.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trading.entity.ForgotPasswordTokenEntity;

@Repository
public interface ForgotPasswordRepository extends JpaRepository<ForgotPasswordTokenEntity, String>{
	ForgotPasswordTokenEntity findByUserId(String userId);
}
