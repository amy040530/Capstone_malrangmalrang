package com.malrang.careertinder.global.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";
    private static final String CLAIM_TYPE = "type";

    private final SecretKey key;
    private final long accessValidityMillis;
    private final long refreshValidityMillis;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.access-token-validity-seconds}") long accessValiditySeconds,
                            @Value("${jwt.refresh-token-validity-seconds}") long refreshValiditySeconds) {
        // HS256은 32바이트(영문 32자) 이상의 비밀키가 필요하다
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessValidityMillis = accessValiditySeconds * 1000;
        this.refreshValidityMillis = refreshValiditySeconds * 1000;
    }

    public String createAccessToken(Long userId) {
        return createToken(userId, TYPE_ACCESS, accessValidityMillis);
    }

    public String createRefreshToken(Long userId) {
        return createToken(userId, TYPE_REFRESH, refreshValidityMillis);
    }

    /** 서명이 맞고, 만료되지 않았고, 종류(access/refresh)가 맞는지 */
    public boolean isValid(String token, String expectedType) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            return expectedType.equals(parse(token).get(CLAIM_TYPE, String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Long getUserId(String token) {
        return Long.valueOf(parse(token).getSubject());
    }

    public Date getExpiration(String token) {
        return parse(token).getExpiration();
    }

    private String createToken(Long userId, String type, long validityMillis) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(CLAIM_TYPE, type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + validityMillis))
                .signWith(key)
                .compact();
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
