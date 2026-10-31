package com.trading.service;

import java.util.List;

import com.trading.entity.AssetEntity;
import com.trading.entity.CoinEntity;
import com.trading.entity.UserEntity;

public interface AssetService {
	AssetEntity createAsset(UserEntity user, CoinEntity coin, double quantity);
	
	AssetEntity getAssetById(Long assetId) throws Exception;
	
	AssetEntity getAssetByUserIdAndId(Long userId, Long assetId);
	
	List<AssetEntity> getUsersAssets(Long userId);
	
	AssetEntity updateAsset(Long assetId, double quantity) throws Exception;
	
	AssetEntity findAssetByUserIdAndCoinId(Long userId, String coinId);
	
	void deleteAsset(Long assetId);
}
