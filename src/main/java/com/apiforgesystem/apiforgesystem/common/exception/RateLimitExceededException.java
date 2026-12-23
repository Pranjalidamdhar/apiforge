package com.apiforgesystem.apiforgesystem.common.exception;

import lombok.Getter;

@Getter
public class RateLimitExceededException extends RuntimeException {

    private final int limit;
    private final long retryAfterSeconds;

    public RateLimitExceededException(int limit, long retryAfterSeconds) {
        super("Rate limit exceeded. Try again in " + retryAfterSeconds + " seconds.");
        this.limit = limit;
        this.retryAfterSeconds = retryAfterSeconds;
    }
}