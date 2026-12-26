package com.apiforgesystem.apiforgesystem.gateway;

public record GatewayPrincipal(
        Long apiKeyId,
        Long subscriptionId,
        Long apiId,
        String apiSlug,
        Long consumerId,
        Integer rateLimitPerMinute,
        String baseUrl
) {
}
