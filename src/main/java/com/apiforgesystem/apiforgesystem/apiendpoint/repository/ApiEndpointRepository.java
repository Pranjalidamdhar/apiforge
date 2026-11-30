package com.apiforgesystem.apiforgesystem.apiendpoint.repository;

import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.apiendpoint.entity.ApiEndpoint;
import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiEndpointRepository extends JpaRepository<ApiEndpoint,Long> {
    boolean existsByApiIdAndHttpMethodAndPathPattern(
            Long apiId, HttpMethodType httpMethod, String pathPattern);

    List<ApiEndpoint> findByApiId(Long apiId);}
