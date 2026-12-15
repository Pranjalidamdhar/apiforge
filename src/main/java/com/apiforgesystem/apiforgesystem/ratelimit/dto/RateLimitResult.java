package com.apiforgesystem.apiforgesystem.ratelimit.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RateLimitResult {

    private boolean allowed;
    private int limit;
    private int remaining;
    private Long retryAfterSeconds;

}
