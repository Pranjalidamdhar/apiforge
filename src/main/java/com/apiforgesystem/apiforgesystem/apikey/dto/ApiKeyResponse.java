package com.apiforgesystem.apiforgesystem.apikey.dto;

import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKeyStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ApiKeyResponse {

    private Long id;
    private String keyPrefix;
    private ApiKeyStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime revokedAt;
    private Long subscriptionId;
    private String apiName;

}
