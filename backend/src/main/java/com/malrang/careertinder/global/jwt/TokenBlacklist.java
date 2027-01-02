package com.malrang.careertinder.global.jwt;

import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 로그아웃한 토큰, 이미 쓴 리프레시 토큰을 막는 목록.
 * TODO(재은): 지금은 메모리에만 있어서 서버를 다시 켜면 사라진다. 배포 전에 DB 테이블이나 Redis로 옮기기.
 */
@Component
public class TokenBlacklist {

    /** 토큰 → 만료 시각 */
    private final Map<String, Date> tokens = new ConcurrentHashMap<>();

    public void add(String token, Date expiresAt) {
        if (token != null) {
            tokens.put(token, expiresAt);
        }
    }

    public boolean contains(String token) {
        removeExpired();
        return tokens.containsKey(token);
    }

    private void removeExpired() {
        Date now = new Date();
        tokens.entrySet().removeIf(entry -> entry.getValue().before(now));
    }
}
