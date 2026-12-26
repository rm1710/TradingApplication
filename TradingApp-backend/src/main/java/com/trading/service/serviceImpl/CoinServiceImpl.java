package com.trading.service.serviceImpl;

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
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trading.entity.CoinEntity;
import com.trading.models.RoiModel;
import com.trading.repository.CoinRepository;
import com.trading.service.CoinService;
import com.trading.utils.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoinServiceImpl implements CoinService {

    private final CoinRepository coinRepository;
    private final ObjectMapper objectMapper;
    private RestTemplate restTemplate;

    @Value("${spring.coin-api.coin-gecko.base-url}")
    private String coinGeckoBaseUrl;

    @Value("${spring.coin-api.coin-gecko.api-key}")
    private String coinGeckoApiKey;

    @Value("${spring.coin-api.coin-gecko.vs-currency}")
    private String vsCurrency;

    @Value("${spring.coin-api.coin-gecko.per-page}")
    private int perPage;

    @Override
    public List<CoinEntity> getCoinList(int page) throws Exception {

        String coinUrl = coinGeckoBaseUrl + "/coins/markets" + "?vs_currency=" + vsCurrency + "&per_page=" + perPage
                + "&page=" + page + "&api_key=" + coinGeckoApiKey;

        try {

            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters", headers);
            ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);
            log.info("CoinGecko coin list response received successfully");
            List<CoinEntity> coinList = objectMapper.readValue(response.getBody(), new TypeReference<List<CoinEntity>>() { });
            return coinList;

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("CoinGecko API Error: {}", e.getMessage());
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public String getMarketChart(String coinId, int days) {

        String coinUrl = coinGeckoBaseUrl + "/coins/" + coinId + "/market_chart" + "?vs_currency=" + vsCurrency
                + "&days=" + days + "&api_key=" + coinGeckoApiKey;

        try {

            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters", headers);
            ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);
            log.info("Market chart fetched successfully for coin: {}", coinId);
            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("CoinGecko API Error for coin {}: {}", coinId, e.getMessage());
            return null;
        }
    }

    @Override
    public String getCoinDetails(String coinId) throws Exception {

        String coinUrl = coinGeckoBaseUrl + "/coins/" + coinId;

        try {

            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(List.of(APPLICATION_JSON));
            HttpEntity<Void> entity = new HttpEntity<>(headers);
             
            ResponseEntity<String> response = restTemplate.exchange(coinUrl, GET, entity, String.class);

            String responseBody = response.getBody();

            if (responseBody == null || responseBody.isBlank()) {
                throw new Exception("Empty response received from CoinGecko API");
            }

            JsonNode jsonNode = objectMapper.readTree(responseBody);

            JsonNode marketData = jsonNode.path("market_data");

            if (marketData.isMissingNode() || marketData.isNull()) {
                throw new Exception("Market data not found for coin: " + coinId);
            }

            CoinEntity coin = new CoinEntity();

            coin.setId(CoinJsonUtil.getText(jsonNode, "id"));
            coin.setName(CoinJsonUtil.getText(jsonNode, "name"));
            coin.setSymbol(CoinJsonUtil.getText(jsonNode, "symbol"));
            coin.setImage(CoinJsonUtil.getText(jsonNode.path("image"), "large"));
            coin.setCurrentPrice(CoinJsonUtil.getCurrencyDecimal(marketData, "current_price"));
            coin.setMarketCap(CoinJsonUtil.getCurrencyDecimal(marketData, "market_cap"));
            coin.setMarketCapRank(CoinJsonUtil.getInteger(jsonNode, "market_cap_rank"));
            coin.setFullyDilutedValuation(CoinJsonUtil.getCurrencyDecimal(marketData, "fully_diluted_valuation"));
            coin.setTotalVolume(CoinJsonUtil.getCurrencyDecimal(marketData, "total_volume"));
            coin.setHigh24h(CoinJsonUtil.getCurrencyDecimal(marketData, "high_24h"));
            coin.setLow24h(CoinJsonUtil.getCurrencyDecimal(marketData, "low_24h"));
            coin.setPriceChange24h(CoinJsonUtil.getCurrencyDecimal(marketData, "price_change_24h"));
            coin.setPriceChangePercentage24h(CoinJsonUtil.getDecimal(marketData, "price_change_percentage_24h"));
            coin.setMarketCapChange24h(CoinJsonUtil.getDecimal(marketData, "market_cap_change_24h"));
            coin.setMarketCapChangePercentage24h(CoinJsonUtil.getDecimal(marketData, "market_cap_change_percentage_24h"));
            coin.setCirculatingSupply(CoinJsonUtil.getDecimal(marketData, "circulating_supply"));
            coin.setTotalSupply(CoinJsonUtil.getDecimal(marketData, "total_supply"));
            coin.setMaxSupply(CoinJsonUtil.getDecimal(marketData, "max_supply"));
            coin.setAth(CoinJsonUtil.getCurrencyDecimal(marketData, "ath"));
            coin.setAthChangePercentage(CoinJsonUtil.getCurrencyDecimal(marketData, "ath_change_percentage"));
            coin.setAthDate(CoinJsonUtil.getInstant(marketData, "ath_date"));
            coin.setAtl(CoinJsonUtil.getCurrencyDecimal(marketData, "atl"));
            coin.setAtlChangePercentage(CoinJsonUtil.getCurrencyDecimal(marketData, "atl_change_percentage"));
            coin.setAtlDate(CoinJsonUtil.getInstant(marketData, "atl_date"));

            JsonNode roi = jsonNode.path("roi");

            if (!roi.isMissingNode() && !roi.isNull()) {

                RoiModel roiModel = new RoiModel();

                roiModel.setTimes(CoinJsonUtil.getDecimal(roi, "times"));
                roiModel.setCurrency(CoinJsonUtil.getText(roi, "currency"));
                roiModel.setPercentage(CoinJsonUtil.getDecimal(roi, "percentage"));

                coin.setRoi(roiModel);
            }

            coin.setLastUpdated(CoinJsonUtil.getInstant(jsonNode, "last_updated"));

            coinRepository.save(coin);

            log.info("Coin details fetched and saved successfully for: {}", coinId);

            return responseBody;

        } catch (HttpStatusCodeException e) {
            log.error("CoinGecko API Error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw e;

        } catch (ResourceAccessException e) {
            log.error("CoinGecko Connection Error: {}", e.getMessage());
            throw new Exception("Unable to connect to CoinGecko API. Please try again later.", e);

        } catch (Exception e) {
            log.error("Error fetching coin details for {}: {}", coinId, e.getMessage());
            throw e;
        }
    }

    @Override
    public CoinEntity findById(String coinId) throws Exception {

        Optional<CoinEntity> optionalCoin = coinRepository.findById(coinId);

        if (optionalCoin.isEmpty()) {
            throw new Exception("coin not found");
        }

        return optionalCoin.get();
    }

    @Override
    public String searchCoin(String keyword) {

        String coinUrl = coinGeckoBaseUrl + "search?query=" + keyword;

        try {

            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

            ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

            log.info("Coin search completed successfully for keyword: {}", keyword);

            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("CoinGecko API Error: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public String getTop50CoinsByMarketCapRank() {

        String coinUrl = coinGeckoBaseUrl + "/coins/markets" + "?vs_currency=" + vsCurrency + "&order=market_cap_desc"
                + "&per_page=" + perPage + "&page=1";

        try {

            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

            ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

            log.info("Top coins fetched successfully");

            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {

            log.error("CoinGecko API Error: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public String getTradingCoins() {

        String coinUrl = coinGeckoBaseUrl + "/search/trending";

        try {

            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

            ResponseEntity<String> response = restTemplate.exchange(coinUrl, HttpMethod.GET, entity, String.class);

            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {

            log.error("CoinGecko API Error: {}", e.getMessage());
            throw e;
        }
    }
}