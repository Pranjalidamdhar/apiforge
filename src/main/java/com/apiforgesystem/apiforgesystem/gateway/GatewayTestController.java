package com.apiforgesystem.apiforgesystem.gateway;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayTestController {
    @GetMapping("/gateway/ping")
    public String ping(@AuthenticationPrincipal GatewayPrincipal p) {
        return "slug=" + p.apiSlug() + " limit=" + p.rateLimitPerMinute();
    }
}