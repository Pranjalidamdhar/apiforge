package com.apiforgesystem.apiforgesystem.analytics.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiUsage {
    private Long apiId;
    private String apiName;
    private Long requestCount;
}
