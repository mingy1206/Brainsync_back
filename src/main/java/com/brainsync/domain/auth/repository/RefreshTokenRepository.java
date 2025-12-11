package com.brainsync.domain.auth.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String KEY_PREFIX = "refresh:";

    // Refresh Token 저장 (유효기간 7일 예시)
    public void save(Long userId, String refreshToken) {
        String key = KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(key, refreshToken, 7, TimeUnit.DAYS);
    }

    // Refresh Token 조회
    public String findByUserId(Long userId) {
        return redisTemplate.opsForValue().get(KEY_PREFIX + userId);
    }

    // Refresh Token 삭제 (로그아웃 시 사용 가능)
    public void delete(Long userId) {
        redisTemplate.delete(KEY_PREFIX + userId);
    }
}