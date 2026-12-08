package com.apiforgesystem.apiforgesystem.api.controller;



import com.apiforgesystem.apiforgesystem.api.dto.ApiDetailResponse;
import com.apiforgesystem.apiforgesystem.api.dto.ApiResponse;
import com.apiforgesystem.apiforgesystem.api.dto.ApiSummaryResponse;
import com.apiforgesystem.apiforgesystem.api.dto.CreateApiRequest;
import com.apiforgesystem.apiforgesystem.api.service.ApiService;
import com.apiforgesystem.apiforgesystem.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/apis")
@RequiredArgsConstructor
public class ApiController {


    private final ApiService apiService;

    @PostMapping
    @PreAuthorize("hasRole('API_OWNER')")
    public ResponseEntity<ApiResponse> createApi(
            @Valid @RequestBody CreateApiRequest request,
            @AuthenticationPrincipal CustomUserDetails principal){
        ApiResponse response = apiService.createApi(request, principal.getUser());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<ApiSummaryResponse>> listApis(Pageable pageable) {
        return ResponseEntity.ok(apiService.listActiveApis(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiDetailResponse> getApi(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal){
        return ResponseEntity.ok(apiService.getApiDetail(id,principal.getUser()));
    }


}
