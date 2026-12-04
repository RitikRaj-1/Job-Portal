package com.ritik.job.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtUtil {

  private SecretKey secretKey;

  private SecretKey secretKey() {
    if (secretKey == null) {
      secretKey = Keys.hmacShaKeyFor(JwtConstant.secret().getBytes(StandardCharsets.UTF_8));
    }
    return secretKey;
  }

  public Claims extractClaims(String token) {
    return Jwts.parser()
      .verifyWith(secretKey())
      .build()
      .parseSignedClaims(token)
      .getPayload();
  }

  public String extractEmail(String token) {
    return extractClaims(token).get("email", String.class);
  }

  public String extractAuthorities(String token) {
    return extractClaims(token).get("authorities", String.class);
  }

  public Long extractUserId(String token) {
    return extractClaims(token).get("userId", Long.class);
  }

  public boolean isTokenValid(String token) {
    try {
      extractClaims(token);
      return true;
    } catch (Exception e){
      return false;
    }
  }
}
