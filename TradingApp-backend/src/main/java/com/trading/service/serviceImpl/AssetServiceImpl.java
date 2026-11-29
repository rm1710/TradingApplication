package com.trading.service.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.AssetEntity;
import com.trading.entity.CoinEntity;
import com.trading.entity.UserEntity;
import com.trading.repository.AssetRepository;
import com.trading.service.AssetService;

@Service
public class AssetServiceImpl implements AssetService {
	
	
	@Autowired
	private AssetRepository assetRepository;
	

	@Override
	public AssetEntity createAsset(UserEntity user, CoinEntity coin, double quantity) {
		AssetEntity asset= new AssetEntity();
		asset.setUser(user);
		asset.setCoin(coin);
		asset.setQuantity(quantity);
		asset.setBuyPrice(coin.getCurrentPrice());
		return assetRepository.save(asset);
	}

	@Override
	public AssetEntity getAssetById(Long assetId) throws Exception {
		return assetRepository.findById(assetId).orElseThrow(()->new Exception("asset not found"));
	}

	@Override
	public AssetEntity getAssetByUserIdAndId(Long userId, Long assetId) {
		return null;
	}

	@Override
	public List<AssetEntity> getUsersAssets(Long userId) {
		return assetRepository.findByUserId(userId);
	}

	@Override
	public AssetEntity updateAsset(Long assetId, double quantity) throws Exception {
		AssetEntity oldAsset= getAssetById(assetId);
		oldAsset.setQuantity(quantity);
		return assetRepository.save(oldAsset);
	}

	@Override
	public AssetEntity findAssetByUserIdAndCoinId(Long userId, String coinId) {
		return assetRepository.findByUserIdAndCoinId(userId, coinId);
	}

	@Override
	public void deleteAsset(Long assetId) {
		assetRepository.deleteById(assetId);
	}

}
