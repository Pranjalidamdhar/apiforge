package com.apiforgesystem.apiforgesystem.ratelimit.service;

import com.apiforgesystem.apiforgesystem.ratelimit.dto.RateLimitResult;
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

    public RateLimitResult check(Long subscriptionId, int limitPerMinute) {
        long nowSeconds = Instant.now().getEpochSecond();
        long currentMinute = nowSeconds / 60;
        String key = "rate:" + subscriptionId + ":" + currentMinute;

        Long count = redisTemplate.opsForValue().increment(key);

        if (count != null && count == 1) {
            redisTemplate.expire(key, KEY_TTL);
        }

        long used = (count == null) ? Long.MAX_VALUE : count;
        boolean allowed = used <= limitPerMinute;
        int remaining = (int) Math.max(0, limitPerMinute - used);
        long retryAfter = allowed ? 0 : 60 - (nowSeconds % 60);

        return new RateLimitResult(allowed, limitPerMinute, remaining, retryAfter);
    }
}
