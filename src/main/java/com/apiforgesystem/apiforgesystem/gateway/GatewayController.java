package com.apiforgesystem.apiforgesystem.gateway;

import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import com.apiforgesystem.apiforgesystem.ratelimit.dto.RateLimitResult;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;
    private final GatewayForwarder gatewayForwarder;

    @RequestMapping("/gateway/{slug}/**")
    public ResponseEntity<byte[]> handle(@PathVariable String slug,
                                         HttpServletRequest request,
                                         @AuthenticationPrincipal GatewayPrincipal principal,
                                         @RequestBody(required = false) byte[] body) {

        HttpMethodType method;
        try {
            method = HttpMethodType.valueOf(request.getMethod());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
        }

        String prefix = "/gateway/" + slug;
        String uri = request.getRequestURI();
        String path = uri.length() > prefix.length() ? uri.substring(prefix.length()) : "/";

        RateLimitResult rate = gatewayService.checkAccess(principal, slug, method, path);

        GatewayForwarder.ForwardedResponse upstream = gatewayForwarder.forward(
                principal.baseUrl(), request.getMethod(), path,
                request.getQueryString(), request, body);

        return ResponseEntity.status(upstream.status())
                .headers(h -> h.addAll(upstream.headers()))
                .header("X-RateLimit-Limit", String.valueOf(rate.getLimit()))
                .header("X-RateLimit-Remaining", String.valueOf(rate.getRemaining()))
                .body(upstream.body());
    }
}