package com.apiforgesystem.apiforgesystem.ratelimit.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RateLimiter {

    private static final Duration KEY_TTL = Duration.ofSeconds(70);

    private final StringRedisTemplate redisTemplate;

    public boolean isAllowed(Long subscriptionId, int limitPerMinute) {
        long currentMinute = Instant.now().getEpochSecond() / 60;
        String key = "rate:" + subscriptionId + ":" + currentMinute;

        Long count = redisTemplate.opsForValue().increment(key);

        if (count != null && count == 1) {
            redisTemplate.expire(key, KEY_TTL);
        }

        return count != null && count <= limitPerMinute;
    }
}
