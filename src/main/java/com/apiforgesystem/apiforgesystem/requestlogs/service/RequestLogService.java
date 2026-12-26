package com.apiforgesystem.apiforgesystem.requestlogs.service;

import com.apiforgesystem.apiforgesystem.requestlogs.entity.RequestLog;
import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import com.apiforgesystem.apiforgesystem.requestlogs.repository.RequestLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequestLogService {

    private final RequestLogRepository requestLogRepository;

    @Async("requestLogExecutor")
    public void record(Long apiId, Long apiKeyId, Long consumerId,
                       HttpMethodType method, String path,
                       int statusCode, long responseTimeMs) {
        try {
            RequestLog entry = new RequestLog();
            entry.setApiId(apiId);
            entry.setApiKeyId(apiKeyId);
            entry.setConsumerId(consumerId);
            entry.setMethod(method);
            entry.setPath(path.length() > 255 ? path.substring(0, 255) : path);
            entry.setStatusCode(statusCode);
            entry.setResponseTimeMs(responseTimeMs);
            entry.setRateLimited(statusCode == 429);
            requestLogRepository.save(entry);
        } catch (Exception e) {
            log.error("Could not save request log", e);   // never break the request
        }
    }
}