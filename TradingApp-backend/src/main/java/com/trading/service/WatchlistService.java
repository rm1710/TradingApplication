package com.trading.service;

import com.trading.entity.CoinEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WatchlistEntity;

public interface WatchlistService {
	
	WatchlistEntity findUserWatchlist(Long userId) throws Exception;
	
	WatchlistEntity createWatchlist(UserEntity user);
	
	WatchlistEntity findById(Long id) throws Exception;
	
	CoinEntity addItemToWatchlist(CoinEntity coin, UserEntity user) throws Exception;
	
}
