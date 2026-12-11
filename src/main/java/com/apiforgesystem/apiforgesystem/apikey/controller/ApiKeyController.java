package com.apiforgesystem.apiforgesystem.apikey.controller;

import com.apiforgesystem.apiforgesystem.apikey.dto.ApiKeyCreatedResponse;
import com.apiforgesystem.apiforgesystem.apikey.dto.ApiKeyResponse;
import com.apiforgesystem.apiforgesystem.apikey.service.ApiKeyService;
import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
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
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping("/subscriptions/{id}/api-keys")
    @PreAuthorize("hasRole('API_CONSUMER')")
    public ResponseEntity<ApiKeyCreatedResponse> generateApiKey(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal) {

        ApiKeyCreatedResponse response = apiKeyService.createKey(id, principal.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api-keys/me")
    @PreAuthorize("hasRole('API_CONSUMER')")
    public ResponseEntity<Page<ApiKeyResponse>> myKeys(
            Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(apiKeyService.listMyKeys(principal.getUser(), pageable));
    }

    @PatchMapping("/api-keys/{id}/revoke")
    @PreAuthorize("hasRole('API_CONSUMER')")
    public ResponseEntity<ApiKeyResponse> revokeKey(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(apiKeyService.revokeKey(id, principal.getUser()));
    }
}