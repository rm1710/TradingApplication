package com.trading.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.CoinEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WatchlistEntity;
import com.trading.service.CoinService;
import com.trading.service.UserService;
import com.trading.service.WatchlistService;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {
	@Autowired
	private WatchlistService watchlistService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CoinService coinService;
	
	
	@GetMapping("/user")
	public ResponseEntity<WatchlistEntity> getUserWatchlist(@RequestHeader("Authorization") String jwt) throws Exception{
		UserEntity user = userService.findUserProfileByJwt(jwt);
		
		WatchlistEntity watchlist= watchlistService.findUserWatchlist(user.getId());
		
		return ResponseEntity.ok(watchlist);
	}
	
	
	public ResponseEntity<WatchlistEntity> getWatchlistById(@PathVariable Long watchlistId) throws Exception{
		WatchlistEntity watchlist= watchlistService.findById(watchlistId);
		return ResponseEntity.ok(watchlist);
	}
	
	public ResponseEntity<CoinEntity> addItemToWatchlist(@RequestHeader("Authorization") String jwt, @PathVariable String coinId) throws Exception{
		UserEntity user= userService.findUserProfileByJwt(jwt);
		CoinEntity coin = coinService.findById(coinId);
		CoinEntity addedCoin= watchlistService.addItemToWatchlist(coin, user);
		return ResponseEntity.ok(addedCoin);
	}
}
