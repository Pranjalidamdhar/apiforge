package com.apiforgesystem.apiforgesystem.analytics.controller;


import com.apiforgesystem.apiforgesystem.analytics.dto.ConsumerAnalyticsResponse;
import com.apiforgesystem.apiforgesystem.analytics.service.AnalyticsService;
import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('API_CONSUMER')")
    public ResponseEntity<ConsumerAnalyticsResponse> myAnalytics(
            @RequestParam(defaultValue = "7") int days,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(analyticsService.consumerSummary(principal.getUser(), days));
    }
}