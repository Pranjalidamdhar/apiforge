package com.apiforgesystem.apiforgesystem.apikey.authfilter;

import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKeyStatus;
import com.apiforgesystem.apiforgesystem.apikey.repository.ApiKeyRepository;
import com.apiforgesystem.apiforgesystem.apikey.service.ApiKeyGenerator;
import com.apiforgesystem.apiforgesystem.gateway.GatewayPrincipal;
import com.apiforgesystem.apiforgesystem.subscription.entity.SubscriptionStatus;
import com.apiforgesystem.apiforgesystem.user.UserStatus;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyGenerator generator;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {// 1. Read API key from header
        String apiKey = request.getHeader("X-API-Key");

        if (apiKey == null || apiKey.isBlank()) {
            reject(response, 401, "API key required");
            return;
        }

        // 2. Hash API key and find it in database
        String hash = generator.hash(apiKey);

        var optionalKey =
                apiKeyRepository.findByKeyHashWithSubscription(hash);

        if (optionalKey.isEmpty()) {
            reject(response, 401, "Invalid API key");
            return;
        }

        var key = optionalKey.get();

        // 3. Check API key status
        if (key.getStatus() != ApiKeyStatus.ACTIVE) {
            reject(response, 401, "Invalid API key");
            return;
        }

        // 4. Check subscription status
        if (key.getSubscription().getStatus()
                != SubscriptionStatus.ACTIVE) {

            reject(response, 403, "Subscription is not active");
            return;
        }

        // 5. Check consumer account status
        if (key.getSubscription().getConsumer().getStatus()
                != UserStatus.ACTIVE) {

            reject(response, 403, "Account is not active");
            return;
        }

        // 6. Create GatewayPrincipal
        var subscription = key.getSubscription();
        var api = subscription.getApi();

        GatewayPrincipal principal = new GatewayPrincipal(
                key.getId(),                           // apiKeyId (new)
                subscription.getId(),                  // subscriptionId
                api.getId(),                           // apiId
                api.getSlug(),                         // apiSlug
                subscription.getConsumer().getId(),    // consumerId
                api.getRateLimitPerMinute(),           // rateLimitPerMinute
                api.getBaseUrl());                     // baseUrl

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        List.of()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        // 7. Continue filter chain
        chain.doFilter(request, response);

    }

    private void reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}

