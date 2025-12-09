package com.example.customersupportticketing.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

        private final String SECRET = "my-super-secret-key-my-super-secret-key-123";

        private final long EXPIRATION_MS = 24 * 60 * 60 * 1000; // 1 day

        private Key getSigningKey() {
            return Keys.hmacShaKeyFor(SECRET.getBytes());
        }

        public String extractUsername(String token) {
            return extractClaim(token, Claims::getSubject);
        }

        private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        }

        private Claims extractAllClaims(String token) {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }

        public boolean isTokenValid(String token, String username) {
            final String usernameInToken = extractUsername(token);
            return (usernameInToken.equals(username) && !isTokenExpired(token));
        }

        private boolean isTokenExpired(String token) {
            return extractClaim(token, Claims::getExpiration).before(new Date());
        }

        public String generateToken(String username, Map<String, Object> extraClaims) {
            return Jwts.builder()
                    .setClaims(extraClaims)
                    .setSubject(username)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
        }
    }



