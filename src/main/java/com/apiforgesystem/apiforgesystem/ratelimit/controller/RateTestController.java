package com.apiforgesystem.apiforgesystem.ratelimit.controller;

import com.apiforgesystem.apiforgesystem.ratelimit.dto.RateLimitResult;
import com.apiforgesystem.apiforgesystem.ratelimit.service.RateLimiter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class RateTestController {

        private final RateLimiter rateLimiter;

        public RateTestController(RateLimiter rateLimiter) {
            this.rateLimiter = rateLimiter;
        }

        @GetMapping("/api/v1/rate-test")
        public RateLimitResult test() {
            return rateLimiter.check(1L, 3);
        }
}
