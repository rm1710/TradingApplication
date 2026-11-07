package com.trading.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.WithdrawalEntity;

public interface WithdrawalRepository extends JpaRepository<WithdrawalEntity, Long>{
	List<WithdrawalEntity> findByUserId(Long userId);
}
