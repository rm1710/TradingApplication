package com.trading.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trading.entity.AssetEntity;

@Repository
public interface AssetRepository extends JpaRepository<AssetEntity, Long>{
	List<AssetEntity> findByUserId(Long userId);
	
	AssetEntity findByUserIdAndCoinId(Long userId, String coinId);
	
	
}
