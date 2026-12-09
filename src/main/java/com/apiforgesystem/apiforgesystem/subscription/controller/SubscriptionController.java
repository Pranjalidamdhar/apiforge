package com.apiforgesystem.apiforgesystem.subscription.controller;

import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
import com.apiforgesystem.apiforgesystem.subscription.dto.SubscriptionResponse;
import com.apiforgesystem.apiforgesystem.subscription.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/apis/{id}/subscribe")
    @PreAuthorize("hasRole('API_CONSUMER')")
    public ResponseEntity<SubscriptionResponse> subscribe(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.subscribe(id, principal.getUser()));
    }
}