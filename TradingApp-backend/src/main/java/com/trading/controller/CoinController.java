package com.trading.controller;

import static org.springframework.http.HttpStatus.ACCEPTED;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trading.entity.CoinEntity;
import com.trading.service.CoinService;

@RestController
@RequestMapping("/crypto_coins")
public class CoinController {
	@Autowired
	private CoinService coinService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	
	@GetMapping("/allCoins")
	ResponseEntity<List<CoinEntity>> getCoinList(@RequestParam("page") int page) throws Exception{
		List<CoinEntity> coins= coinService.getCoinList(page);
		return new ResponseEntity<>(coins, ACCEPTED);
	}
	
	
	@GetMapping("/{coinId}/chart")
	ResponseEntity<JsonNode> getMarketChart(@PathVariable String coinId, @RequestParam("days") int days) throws Exception{
		String res= coinService.getMarketChart(coinId,days);
		JsonNode jsonNode= objectMapper.readTree(res);
		
		return new ResponseEntity<>(jsonNode, ACCEPTED);
	}
	
	
	@GetMapping("/search")
	ResponseEntity<JsonNode> searchCoin(@RequestParam("q") String keyword) throws JsonProcessingException{
		String res= coinService.searchCoin(keyword);
		JsonNode jsonNode= objectMapper.readTree(res);
		
		return ResponseEntity.ok(jsonNode);
	}
	
	
	@GetMapping("/top50")
	ResponseEntity<JsonNode> getTop50CoinByMarketCapRank() throws JsonProcessingException{
		String coin= coinService.getTop50CoinsByMarketCapRank();
		JsonNode jsonNode= objectMapper.readTree(coin);
		
		return ResponseEntity.ok(jsonNode);
	}
	
	
	@GetMapping("/trading")
	ResponseEntity<JsonNode> getTradingCoin() throws JsonProcessingException{
		String coin= coinService.getTradingCoins();
		JsonNode jsonNode= objectMapper.readTree(coin);
		
		return ResponseEntity.ok(jsonNode);
	}
	
	@GetMapping("/details/{coinId}")
	ResponseEntity<JsonNode> getCoinDetails(@PathVariable String coinId) throws Exception{
		String coin= coinService.getCoinDetails(coinId);
		JsonNode jsonNode= objectMapper.readTree(coin);
		
		return ResponseEntity.ok(jsonNode);
	}
	
	
}
