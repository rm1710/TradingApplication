package com.trading.service;

import java.util.List;

import com.trading.entity.CoinEntity;

public interface CoinService {

    List<CoinEntity> getCoinList(int page) throws Exception;

    String getMarketChart(String coinId, int days);

    String getCoinDetails(String coinId) throws Exception;

    CoinEntity findById(String coinId) throws Exception;

    String searchCoin(String keyword);

    String getTop50CoinsByMarketCapRank();

    String getTradingCoins();
}