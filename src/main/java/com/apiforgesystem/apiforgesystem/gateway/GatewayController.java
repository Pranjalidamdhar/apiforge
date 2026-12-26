package com.apiforgesystem.apiforgesystem.gateway;

import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import com.apiforgesystem.apiforgesystem.common.exception.GatewayException;
import com.apiforgesystem.apiforgesystem.common.exception.InvalidRequestException;
import com.apiforgesystem.apiforgesystem.common.exception.RateLimitExceededException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.ratelimit.dto.RateLimitResult;
import com.apiforgesystem.apiforgesystem.requestlogs.service.RequestLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.function.Supplier;


@RestController
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;
    private final GatewayForwarder gatewayForwarder;
    private final RequestLogService requestLogService;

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

        return executeAndLog(principal, method, path, () -> {
            RateLimitResult rate = gatewayService.checkAccess(principal, slug, method, path);
            GatewayForwarder.ForwardedResponse upstream = gatewayForwarder.forward(
                    principal.baseUrl(), request.getMethod(), path,
                    request.getQueryString(), request, body);
            return ResponseEntity.status(upstream.status())
                    .headers(h -> h.addAll(upstream.headers()))
                    .header("X-RateLimit-Limit", String.valueOf(rate.getLimit()))
                    .header("X-RateLimit-Remaining", String.valueOf(rate.getRemaining()))
                    .body(upstream.body());
        });
    }


    private <T> ResponseEntity<T> executeAndLog(GatewayPrincipal principal, HttpMethodType method,
                                                String path, Supplier<ResponseEntity<T>> action) {
        long start = System.nanoTime();
        int status = 500;
        try {
            ResponseEntity<T> response = action.get();
            status = response.getStatusCode().value();
            return response;
        } catch (ResourceNotFoundException ex) {
            status = 404; throw ex;
        } catch (RateLimitExceededException ex) {
            status = 429; throw ex;
        } catch (InvalidRequestException ex) {
            status = 400; throw ex;
        } catch (GatewayException ex) {
            status = ex.getStatus().value(); throw ex;
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            try {
                requestLogService.record(principal.apiId(), principal.apiKeyId(),
                        principal.consumerId(), method, path, status, ms);
            } catch (Exception e) {
                // logging must never change the response
            }
        }
    }


}