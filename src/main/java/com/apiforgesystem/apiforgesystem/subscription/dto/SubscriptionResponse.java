package com.apiforgesystem.apiforgesystem.subscription.dto;

import com.apiforgesystem.apiforgesystem.subscription.entity.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class SubscriptionResponse {

    private Long id;
    private Long apiId;
    private String apiName;
    private String slug;
    private String gatewayUrl;
    private SubscriptionStatus status;
    private LocalDateTime createdAt;

}
