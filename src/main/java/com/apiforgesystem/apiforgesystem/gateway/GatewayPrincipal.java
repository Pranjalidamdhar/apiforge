package com.apiforgesystem.apiforgesystem.gateway;

public record GatewayPrincipal(
        Long subscriptionId,
        Long apiId,
        String apiSlug,
        Long consumerId,
        Integer rateLimitPerMinute,
        String baseUrl
) {
}
