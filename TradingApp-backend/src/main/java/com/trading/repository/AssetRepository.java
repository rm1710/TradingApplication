package com.trading.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trading.entity.AssetEntity;

public interface AssetRepository extends JpaRepository<AssetEntity, Long>{
	List<AssetEntity> findByUserId(Long userId);
	
	AssetEntity findByUserIdAndCoinId(Long userId, String coinId);
	
	
}
