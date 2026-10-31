package com.trading.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.AssetEntity;
import com.trading.entity.UserEntity;
import com.trading.service.AssetService;
import com.trading.service.UserService;

@RestController
@RequestMapping("api/asset")
public class AssetController {
	
	@Autowired
	private AssetService assetService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	public AssetController(AssetService assetService) {
		this.assetService= assetService;
	}
	
	@GetMapping("/{assetid}")
	public ResponseEntity<AssetEntity> getAssetById(@PathVariable Long assetId) throws Exception{
		AssetEntity asset= assetService.getAssetById(assetId);
		return ResponseEntity.ok().body(asset);
	}
	
	@GetMapping("/coin/{coinId}/user")
	public ResponseEntity<AssetEntity> getAssetByUserIdAndCoinId(@PathVariable String coinId, @RequestHeader("Authorization") String jwt)throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		AssetEntity asset= assetService.findAssetByUserIdAndCoinId(user.getId(), coinId);
		return ResponseEntity.ok().body(asset);
	}
	
	@GetMapping("/")
	public ResponseEntity<List<AssetEntity>> getAssetsForUser(@RequestHeader("Authorization") String jwt) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		List<AssetEntity> assets= assetService.getUsersAssets(user.getId());
		return ResponseEntity.ok().body(assets);
	}
	
}
