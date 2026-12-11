package com.apiforgesystem.apiforgesystem.apikey.dto;


import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKeyStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ApiKeyCreatedResponse {

    private Long id;
    private String apiKey;
    private String keyPrefix;
    private ApiKeyStatus status;
    private LocalDateTime createdAt;
    private Long subscriptionId;

}
