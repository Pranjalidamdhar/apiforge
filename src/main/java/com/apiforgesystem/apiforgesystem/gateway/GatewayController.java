package com.apiforgesystem.apiforgesystem.gateway;

import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import com.apiforgesystem.apiforgesystem.ratelimit.dto.RateLimitResult;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;

    @RequestMapping("/gateway/{slug}/**")
    public ResponseEntity<String> handle(@PathVariable String slug,
                                         HttpServletRequest request,
                                         @AuthenticationPrincipal GatewayPrincipal principal) {

        HttpMethodType method;
        try {
            method = HttpMethodType.valueOf(request.getMethod());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body("Method not allowed");
        }

        String prefix = "/gateway/" + slug;
        String uri = request.getRequestURI();
        String path = uri.length() > prefix.length() ? uri.substring(prefix.length()) : "/";

        RateLimitResult result = gatewayService.checkAccess(principal, slug, method, path);

        return ResponseEntity.ok()
                .header("X-RateLimit-Limit", String.valueOf(result.getLimit()))
                .header("X-RateLimit-Remaining", String.valueOf(result.getRemaining()))
                .body("allowed");
    }
}