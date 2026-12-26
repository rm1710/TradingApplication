package com.trading.security;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.trading.constants.JwtConstant;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey key = Keys.hmacShaKeyFor(JwtConstant.SECRET_KEY.getBytes());

	public Claims extractClaims(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}

	public String extractEmail(String token) {
		return extractClaims(token).get("email", String.class);
	}

	public String extractAuthorities(String token) {
		return extractClaims(token).get("authorities", String.class);
	}

	public boolean validateToken(String token) {
		try {
			extractClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}