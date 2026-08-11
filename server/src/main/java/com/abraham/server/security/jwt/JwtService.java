package com.abraham.server.security.jwt;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.abraham.server.config.AppConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final AppConfig appConfig;
    
    private SecretKey getSigningKey(){
        byte[] keyBytes = Decoders.BASE64.decode(appConfig.getSecretKey());
        return Keys.hmacShaKeyFor(keyBytes); 
    }

    private Claims extractAllClaims(String token){
        JwtParser parser = Jwts.parser()
            .verifyWith(getSigningKey())
            .build();

        Jws<Claims> signedJwt = parser.parseSignedClaims(token);

        Claims payload = signedJwt.getPayload();
        return payload;
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        final Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token)
                .getExpiration()
                .toInstant()
                .isBefore(Instant.now());
    }

    public boolean isTokenValid(String token, UserDetails userDetails){
        try {
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername())
                        && !isTokenExpired(token);
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String generateToken(UserDetails userDetails){
        return generateToken(new HashMap<>(), userDetails);
    }
    
    public String generateToken(Map<String, Object> customClaims, UserDetails userDetails){
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(appConfig.getExpirationMs());

        String jwt = Jwts.builder()
            .subject(userDetails.getUsername())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiry))
            .claims(customClaims)
            .signWith(getSigningKey(), Jwts.SIG.HS512)
            .compact();

        return jwt;
    }

    public String extractUsername(String token){
        return extractClaim(token, Claims::getSubject);
    }    
}
