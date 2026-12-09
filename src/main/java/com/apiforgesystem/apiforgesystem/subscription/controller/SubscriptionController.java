package com.apiforgesystem.apiforgesystem.subscription.controller;

import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
import com.apiforgesystem.apiforgesystem.subscription.dto.SubscriberResponse;
import com.apiforgesystem.apiforgesystem.subscription.dto.SubscriptionResponse;
import com.apiforgesystem.apiforgesystem.subscription.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/subscriptions/me")
    @PreAuthorize("hasRole('API_CONSUMER')")
    public ResponseEntity<Page<SubscriptionResponse>> mySubscriptions(
            Pageable pageable, @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(subscriptionService.listMySubscriptions(principal.getUser(), pageable));
    }

    @GetMapping("/owner/apis/{id}/subscriptions")
    @PreAuthorize("hasRole('API_OWNER')")
    public ResponseEntity<Page<SubscriberResponse>> subscribers(
            @PathVariable Long id, Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(subscriptionService.listSubscribers(id, principal.getUser(), pageable));
    }

    @PatchMapping("/subscriptions/{id}/revoke")
    @PreAuthorize("hasRole('API_OWNER')")
    public ResponseEntity<SubscriptionResponse> revoke(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(subscriptionService.revoke(id, principal.getUser()));
    }
}