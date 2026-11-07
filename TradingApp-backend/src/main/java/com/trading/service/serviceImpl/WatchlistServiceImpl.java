package com.trading.service.serviceImpl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trading.entity.CoinEntity;
import com.trading.entity.UserEntity;
import com.trading.entity.WatchlistEntity;
import com.trading.repository.WatchlistRepository;
import com.trading.service.*;


@Service
public class WatchlistServiceImpl implements WatchlistService{
	
	@Autowired
	private WatchlistRepository watchlistRepository;
	
	
	@Override
	public WatchlistEntity findUserWatchlist(Long userId) throws Exception {
		WatchlistEntity watchlist= watchlistRepository.findByUserId(userId);
		
		if(watchlist ==null) {
			throw new Exception("watchList not found");
		}
		
		return null;
	}

	@Override
	public WatchlistEntity createWatchlist(UserEntity user) {
		WatchlistEntity watchlist = new WatchlistEntity();
		watchlist.setUser(user);
		return watchlistRepository.save(watchlist);
	}

	@Override
	public WatchlistEntity findById(Long id) throws Exception {
		Optional<WatchlistEntity> watchlistOptional= watchlistRepository.findById(id);
		if(watchlistOptional.isEmpty()) {
			throw new Exception("watchlist not found");
		}
		return watchlistOptional.get();
	}

	@Override
	public CoinEntity addItemToWatchlist(CoinEntity coin, UserEntity user) throws Exception {
		WatchlistEntity watchlist= findUserWatchlist(user.getId());
		if(watchlist.getCoins().contains(coin)) {
			watchlist.getCoins().remove(coin);
		}else {
			watchlist.getCoins().add(coin);
		}
		watchlistRepository.save(watchlist);
		return coin;
	} 
	
}
