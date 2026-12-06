package com.apiforgesystem.apiforgesystem.apiendpoint.dto;

import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpMethod;

@Getter
@AllArgsConstructor
public class EndpointResponse {

    private Long id;
    private Long apiId;
    private HttpMethodType httpMethod;
    private String pathPattern;
    private String description;

}
