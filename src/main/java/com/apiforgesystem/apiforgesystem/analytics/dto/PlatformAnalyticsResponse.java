package com.apiforgesystem.apiforgesystem.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PlatformAnalyticsResponse {
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;
    private long rateLimitViolations;
    private long totalUsers;
    private long totalApis;
    private List<ApiUsage> topApis;
}
