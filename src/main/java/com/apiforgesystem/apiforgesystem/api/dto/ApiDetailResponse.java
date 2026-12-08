package com.apiforgesystem.apiforgesystem.api.dto;


import com.apiforgesystem.apiforgesystem.api.entity.ApiStatus;
import com.apiforgesystem.apiforgesystem.apiendpoint.dto.EndpointResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class ApiDetailResponse {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private String baseUrl;        // only filled for the owner
    private String gatewayUrl;     // filled for everyone
    private int rateLimitPerMinute;
    private ApiStatus status;
    private LocalDateTime createdAt;
    private String ownerName;
    private List<EndpointResponse> endpoints;
}
