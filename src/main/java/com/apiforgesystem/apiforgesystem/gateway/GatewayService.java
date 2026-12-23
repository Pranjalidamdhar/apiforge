package com.apiforgesystem.apiforgesystem.gateway;

import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.entity.ApiStatus;
import com.apiforgesystem.apiforgesystem.api.repository.ApiRepository;
import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import com.apiforgesystem.apiforgesystem.apiendpoint.repository.ApiEndpointRepository;
import com.apiforgesystem.apiforgesystem.common.exception.InvalidRequestException;
import com.apiforgesystem.apiforgesystem.common.exception.RateLimitExceededException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.ratelimit.dto.RateLimitResult;
import com.apiforgesystem.apiforgesystem.ratelimit.service.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.pattern.PathPatternParser;

@Service
@RequiredArgsConstructor
public class GatewayService {

    private final ApiRepository apiRepository;
    private final ApiEndpointRepository apiEndpointRepository;
    private final RateLimiter rateLimiter;

    @Transactional(readOnly = true)
    public RateLimitResult checkAccess(GatewayPrincipal principal, String slug,
                                       HttpMethodType method, String path) {

        // 1. The key must belong to the API in the URL
        if (!principal.apiSlug().equals(slug)) {
            throw new ResourceNotFoundException("API not found");
        }

        // 2. The API must still be active (the owner may have deactivated it)
        Api api = apiRepository.findById(principal.apiId())
                .filter(a -> a.getStatus() == ApiStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("API not found"));

        // 3. Method + path must match a registered endpoint
        String normalized = normalizePath(path);
        PathContainer requestPath = PathContainer.parsePath(normalized);

        boolean registered = apiEndpointRepository.findByApiId(api.getId()).stream()
                .filter(e -> e.getHttpMethod() == method)
                .anyMatch(e -> PathPatternParser.defaultInstance
                        .parse(e.getPathPattern())
                        .matches(requestPath));

        if (!registered) {
            throw new ResourceNotFoundException("Endpoint not found");
        }

        // 4. Rate limit (uses the API's current limit, not the one stored at login time)
        RateLimitResult result = rateLimiter.check(principal.subscriptionId(),
                api.getRateLimitPerMinute());

        if (!result.isAllowed()) {
            throw new RateLimitExceededException(result.getLimit(), result.getRetryAfterSeconds());
        }

        return result;
    }

    private String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }
        if (path.contains("..") || path.contains("//") || path.contains("\\")) {
            throw new InvalidRequestException("Invalid path");
        }
        String p = path.startsWith("/") ? path : "/" + path;
        if (p.length() > 1 && p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        return p;
    }
}