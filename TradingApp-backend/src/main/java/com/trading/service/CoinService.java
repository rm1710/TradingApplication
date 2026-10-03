package com.trading.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

@Service
public class CoinService {

    @Autowired
    private CoinRepository coinRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${spring.coin-api.coin-gecko.base-url}")
    private String coinGeckoBaseUrl;

    @Value("${spring.coin-api.coin-gecko.api-key}")
    private String coinGeckoApiKey;

    @Value("${spring.coin-api.coin-gecko.vs-currency}")
    private String vsCurrency;

    @Value("${spring.coin-api.coin-gecko.per-page}")
    private int perPage;


    public List<CoinEntity> getCoinList(int page) throws Exception{

    	String coinUrl = coinGeckoBaseUrl
    	        + "/coins/markets"
    	        + "?vs_currency=" + vsCurrency
    	        + "&per_page=" + perPage
    	        + "&page=" + page
    	        + "&api_key=" + coinGeckoApiKey;

        RestTemplate restTemplate = new RestTemplate();

        try {

            HttpHeaders headers = new HttpHeaders();

            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    coinUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            System.out.println("Response: " + response.getBody());
            
            List<CoinEntity> coinList= objectMapper.readValue(response.getBody(),new TypeReference<List<CoinEntity>>() {});
            return coinList;
            

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new Exception(e.getMessage());
        }
    }


    public String getMarketChart(String coinId, int days) {

        String coinUrl = coinGeckoBaseUrl
                + "/coins/" + coinId + "/market_chart"
                + "?vs_currency=" + vsCurrency
                + "&days=" + days
                + "&api_key=" + coinGeckoApiKey;

        RestTemplate restTemplate = new RestTemplate();

        try {

            HttpHeaders headers = new HttpHeaders();

            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    coinUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            System.out.println("Response: " + response.getBody());

            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            System.out.println("CoinGecko API Error: " + e.getMessage());
            return null;
        }
    }


    public String getCoinDetails(String coinId) throws Exception{
    	String coinUrl = coinGeckoBaseUrl+ "/coins/" + coinId;

        RestTemplate restTemplate = new RestTemplate();

        try {

            HttpHeaders headers = new HttpHeaders();

            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    coinUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            JsonNode jsonNode= objectMapper.readTree(response.getBody());
            CoinEntity coin= new CoinEntity();
            coin.setId(jsonNode.get("id").asText());
            coin.setName(jsonNode.get("name").asText());
            coin.setSymbol(jsonNode.get("symbol").asText());
            coin.setImage(jsonNode.get("image").get("large").asText());
            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            System.out.println("CoinGecko API Error: " + e.getMessage());
        }
    }


    public String searchCoin(String keyword) {
        return null;
    }


    public String getTop50CoinsByMarketCapRank() {
        return null;
    }


    public String getTradingCoins() {
        return null;
    }
}