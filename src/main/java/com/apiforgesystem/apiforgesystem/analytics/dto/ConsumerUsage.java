package com.apiforgesystem.apiforgesystem.analytics.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ConsumerUsage {

    private Long consumerId;
    private String username;
    private Long request;

}
