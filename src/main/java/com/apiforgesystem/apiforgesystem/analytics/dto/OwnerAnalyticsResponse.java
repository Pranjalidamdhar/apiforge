package com.apiforgesystem.apiforgesystem.analytics.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class OwnerAnalyticsResponse {

    private Long apiId;
    private String apiName;
    private long totalRequest;
    private long successfulRequests;
    private long failedRequests;
    private long rateLimitViolations;
    private double averageResponseTimesMs;
    private List<ConsumerUsage> perConsumer;

}
