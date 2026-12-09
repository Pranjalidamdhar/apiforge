package com.apiforgesystem.apiforgesystem.subscription.dto;

import com.apiforgesystem.apiforgesystem.subscription.entity.SubscriptionStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SubscriberResponse {
    private Long subscriptionId;
    private String consumerUsername;
    private SubscriptionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime revokedAt;
}