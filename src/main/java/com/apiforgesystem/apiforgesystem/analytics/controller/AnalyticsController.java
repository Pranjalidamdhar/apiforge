package com.apiforgesystem.apiforgesystem.analytics.controller;


import com.apiforgesystem.apiforgesystem.analytics.dto.ConsumerAnalyticsResponse;
import com.apiforgesystem.apiforgesystem.analytics.dto.OwnerAnalyticsResponse;
import com.apiforgesystem.apiforgesystem.analytics.service.AnalyticsService;
import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/owner/apis/{id}")
    @PreAuthorize("hasRole('API_OWNER')")
    public ResponseEntity<OwnerAnalyticsResponse> ownerAnalytics(
            @PathVariable Long id,
            @RequestParam(defaultValue = "7") int days,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(analyticsService.ownerSummary(id, principal.getUser(), days));
    }

}