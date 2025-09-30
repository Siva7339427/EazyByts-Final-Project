package com.example.newsaggregator.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

  @Value("${app.jwt.secret}")
  private String secret;

  @Value("${app.jwt.expirationMs}")
  private long expirationMs;

  private Key key() {
    return Keys.hmacShaKeyFor(secret.getBytes());
  }

  public String generateToken(String username){
    Date now = new Date();
    Date expiry = new Date(now.getTime() + expirationMs);
    return Jwts.builder().setSubject(username).setIssuedAt(now).setExpiration(expiry).signWith(key(), SignatureAlgorithm.HS256).compact();
  }

  public String extractUsername(String token){
    try {
      return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody().getSubject();
    } catch (JwtException e){
      return null;
    }
  }
}

