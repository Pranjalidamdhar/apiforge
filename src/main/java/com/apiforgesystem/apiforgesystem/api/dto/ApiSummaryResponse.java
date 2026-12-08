package com.apiforgesystem.apiforgesystem.api.dto;

import com.apiforgesystem.apiforgesystem.api.entity.ApiStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ApiSummaryResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String gatewayUrl;
    private int rateLimitPerMinute;
    private ApiStatus status;
    private LocalDateTime createdAt;
    private String ownerName;
}
