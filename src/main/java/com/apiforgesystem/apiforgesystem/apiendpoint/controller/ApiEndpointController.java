package com.apiforgesystem.apiforgesystem.apiendpoint.controller;

import com.apiforgesystem.apiforgesystem.apiendpoint.dto.CreateEndpointRequest;
import com.apiforgesystem.apiforgesystem.apiendpoint.dto.EndpointResponse;
import com.apiforgesystem.apiforgesystem.apiendpoint.service.ApiEndpointService;
import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/apis")
@RequiredArgsConstructor
public class ApiEndpointController {

    private final ApiEndpointService apiEndpointService;


    @PostMapping("/{apiId}/endpoints")
    @PreAuthorize("hasRole('API_OWNER')")
    public ResponseEntity<EndpointResponse> addEndpoint(
            @PathVariable Long apiId,
            @Valid @RequestBody CreateEndpointRequest request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        EndpointResponse response = apiEndpointService.addEndpoint(apiId, request, principal.getUser());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
