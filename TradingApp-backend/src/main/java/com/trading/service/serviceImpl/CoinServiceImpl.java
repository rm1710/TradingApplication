package com.trading.service.serviceImpl;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trading.entity.CoinEntity;
import com.trading.repository.CoinRepository;
import com.trading.service.CoinService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CoinServiceImpl implements CoinService {

	private final CoinRepository coinRepository;

	private final ObjectMapper objectMapper;

	@Value("${spring.coin-api.coin-gecko.base-url}")
	private String coinGeckoBaseUrl;

	@Value("${spring.coin-api.coin-gecko.api-key}")
	private String coinGeckoApiKey;

	@Value("${spring.coin-api.coin-gecko.vs-currency}")
	private String vsCurrency;

	@Value("${spring.coin-api.coin-gecko.per-page}")
	private int perPage;

	// =========================================================
	// GET COIN LIST
	// =========================================================

	@Override
	public List<CoinEntity> getCoinList(int page) throws Exception {

		String coinUrl = coinGeckoBaseUrl + "/coins/markets" + "?vs_currency=" + vsCurrency + "&per_page=" + perPage
				+ "&page=" + page + "&api_key=" + coinGeckoApiKey;

		RestTemplate restTemplate = new RestTemplate();

		try {

			HttpHeaders headers = new HttpHeaders();

			HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

			ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

			System.out.println("Response: " + response.getBody());

			List<CoinEntity> coinList = objectMapper.readValue(response.getBody(),
					new TypeReference<List<CoinEntity>>() {
					});

			return coinList;

		} catch (HttpClientErrorException | HttpServerErrorException e) {

			throw new Exception(e.getMessage());
		}
	}

	// =========================================================
	// GET MARKET CHART
	// =========================================================

	@Override
	public String getMarketChart(String coinId, int days) {

		String coinUrl = coinGeckoBaseUrl + "/coins/" + coinId + "/market_chart" + "?vs_currency=" + vsCurrency
				+ "&days=" + days + "&api_key=" + coinGeckoApiKey;

		RestTemplate restTemplate = new RestTemplate();

		try {

			HttpHeaders headers = new HttpHeaders();

			HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

			ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

			System.out.println("Response: " + response.getBody());

			return response.getBody();

		} catch (HttpClientErrorException | HttpServerErrorException e) {

			System.out.println("CoinGecko API Error: " + e.getMessage());

			return null;
		}
	}

	// =========================================================
	// GET COIN DETAILS
	// =========================================================

	@Override
	public String getCoinDetails(String coinId) throws Exception {

		String coinUrl = coinGeckoBaseUrl + "/coins/" + coinId;

		RestTemplate restTemplate = new RestTemplate();

		try {

			HttpHeaders headers = new HttpHeaders();

			headers.set("Accept", "application/json");

			HttpEntity<Void> entity = new HttpEntity<>(headers);

			ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

			JsonNode jsonNode = objectMapper.readTree(response.getBody());

			// =================================================
			// BASIC DETAILS
			// =================================================

			CoinEntity coin = new CoinEntity();

			coin.setId(jsonNode.get("id").asText());

			coin.setName(jsonNode.get("name").asText());

			coin.setSymbol(jsonNode.get("symbol").asText());

			coin.setImage(jsonNode.get("image").get("large").asText());

			// =================================================
			// MARKET DATA
			// =================================================

			JsonNode marketData = jsonNode.get("market_data");

			coin.setCurrentPrice(marketData.get("current_price").get("inr").decimalValue());

			coin.setMarketCap(marketData.get("market_cap").get("inr").decimalValue());

			coin.setMarketCapRank(marketData.get("market_cap_rank").asInt());

			coin.setFullyDilutedValuation(marketData.get("fully_diluted_valuation").get("inr").decimalValue());

			coin.setTotalVolume(marketData.get("total_volume").get("inr").decimalValue());

			coin.setHigh24h(marketData.get("high_24h").get("inr").decimalValue());

			coin.setLow24h(marketData.get("low_24h").get("inr").decimalValue());

			coin.setPriceChange24h(marketData.get("price_change_24h").get("inr").decimalValue());

			coin.setPriceChangePercentage24h(marketData.get("price_change_percentage_24h").decimalValue());

			coin.setMarketCapChange24h(marketData.get("market_cap_change_24h").decimalValue());

			coin.setMarketCapChangePercentage24h(marketData.get("market_cap_change_percentage_24h").decimalValue());

			coin.setCirculatingSupply(marketData.get("circulating_supply").decimalValue());

			coin.setTotalSupply(marketData.get("total_supply").decimalValue());

			// =================================================
			// MAX SUPPLY
			// =================================================

			if (marketData.get("max_supply") != null && !marketData.get("max_supply").isNull()) {

				coin.setMaxSupply(marketData.get("max_supply").decimalValue());
			}

			// =================================================
			// ATH
			// =================================================

			JsonNode ath = marketData.get("ath");

			JsonNode athChangePercentage = marketData.get("ath_change_percentage");

			JsonNode athDate = marketData.get("ath_date");

			if (ath != null && ath.get("inr") != null) {

				coin.setAth(ath.get("inr").decimalValue());
			}

			if (athChangePercentage != null && athChangePercentage.get("inr") != null) {

				coin.setAthChangePercentage(athChangePercentage.get("inr").decimalValue());
			}

			if (athDate != null && athDate.get("inr") != null) {

				coin.setAthDate(Instant.parse(athDate.get("inr").asText()));
			}

			// =================================================
			// ATL
			// =================================================

			JsonNode atl = marketData.get("atl");

			JsonNode atlChangePercentage = marketData.get("atl_change_percentage");

			JsonNode atlDate = marketData.get("atl_date");

			if (atl != null && atl.get("inr") != null) {

				coin.setAtl(atl.get("inr").decimalValue());
			}

			if (atlChangePercentage != null && atlChangePercentage.get("inr") != null) {

				coin.setAtlChangePercentage(atlChangePercentage.get("inr").decimalValue());
			}

			if (atlDate != null && atlDate.get("inr") != null) {

				coin.setAtlDate(Instant.parse(atlDate.get("inr").asText()));
			}

			// =================================================
			// ROI
			// =================================================

			JsonNode roi = jsonNode.get("roi");

			if (roi != null && !roi.isNull()) {

				JsonNode percentage = roi.get("percentage");

				if (percentage != null && !percentage.isNull()) {

					coin.setRoi(percentage.decimalValue());
				}
			}

			// =================================================
			// LAST UPDATED
			// =================================================

			JsonNode lastUpdated = jsonNode.get("last_updated");

			if (lastUpdated != null && !lastUpdated.isNull()) {

				coin.setLastUpdated(Instant.parse(lastUpdated.asText()));
			}

			// =================================================
			// SAVE COIN
			// =================================================

			coinRepository.save(coin);

			return response.getBody();

		} catch (HttpClientErrorException | HttpServerErrorException e) {

			System.out.println("CoinGecko API Error: " + e.getMessage());

			throw e;
		}
	}

	// =========================================================
	// FIND COIN BY ID
	// =========================================================

	@Override
	public CoinEntity findById(String coinId) throws Exception {

		Optional<CoinEntity> optionalCoin = coinRepository.findById(coinId);

		if (optionalCoin.isEmpty()) {
			throw new Exception("coin not found");
		}

		return optionalCoin.get();
	}

	// =========================================================
	// SEARCH COIN
	// =========================================================

	@Override
	public String searchCoin(String keyword) {

		String coinUrl = coinGeckoBaseUrl + "search?query=" + keyword;

		RestTemplate restTemplate = new RestTemplate();

		try {

			HttpHeaders headers = new HttpHeaders();

			HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

			ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

			System.out.println("Response: " + response.getBody());

			return response.getBody();

		} catch (HttpClientErrorException | HttpServerErrorException e) {

			System.out.println("CoinGecko API Error: " + e.getMessage());

			return null;
		}
	}

	// =========================================================
	// GET TOP 50 COINS
	// =========================================================

	@Override
	public String getTop50CoinsByMarketCapRank() {

		String coinUrl = coinGeckoBaseUrl + "/coins/markets" + "?vs_currency=" + vsCurrency + "&order=market_cap_desc"
				+ "&per_page=" + perPage + "&page=1";

		RestTemplate restTemplate = new RestTemplate();

		try {

			HttpHeaders headers = new HttpHeaders();

			HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

			ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

			System.out.println("Response: " + response.getBody());

			return response.getBody();

		} catch (HttpClientErrorException | HttpServerErrorException e) {

			System.out.println("CoinGecko API Error: " + e.getMessage());

			throw e;
		}
	}

	// =========================================================
	// GET TRENDING COINS
	// =========================================================

	@Override
	public String getTradingCoins() {

		String coinUrl = coinGeckoBaseUrl + "/search/trending";

		RestTemplate restTemplate = new RestTemplate();

		try {

			HttpHeaders headers = new HttpHeaders();

			HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

			ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

			System.out.println("Response: " + response.getBody());

			return response.getBody();

		} catch (HttpClientErrorException | HttpServerErrorException e) {

			System.out.println("CoinGecko API Error: " + e.getMessage());

			throw e;
		}
	}
}