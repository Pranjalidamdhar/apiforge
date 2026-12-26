package com.apiforgesystem.apiforgesystem.analytics.service;


import com.apiforgesystem.apiforgesystem.analytics.dto.ApiUsage;
import com.apiforgesystem.apiforgesystem.analytics.dto.ConsumerAnalyticsResponse;
import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.repository.ApiRepository;
import com.apiforgesystem.apiforgesystem.requestlogs.ApiRequestCount;
import com.apiforgesystem.apiforgesystem.requestlogs.repository.RequestLogRepository;
import com.apiforgesystem.apiforgesystem.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final RequestLogRepository requestLogRepository;
    private final ApiRepository apiRepository;

    @Transactional(readOnly = true)
    public ConsumerAnalyticsResponse consumerSummary(User consumer, int days) {
        int safeDays = Math.min(Math.max(days, 1), 90);
        LocalDateTime since = LocalDateTime.now().minusDays(safeDays);

        Object[] row = requestLogRepository.summaryForConsumer(consumer.getId(), since).get(0);
        long total = ((Number) row[0]).longValue();
        long ok = ((Number) row[1]).longValue();
        long failed = ((Number) row[2]).longValue();
        long limited = ((Number) row[3]).longValue();

        List<ApiRequestCount> counts =
                requestLogRepository.getRequestCountsByApi(consumer.getId(), since);

        Map<Long, String> names = apiRepository
                .findAllById(counts.stream().map(ApiRequestCount::getApiId).toList())
                .stream().collect(Collectors.toMap(Api::getId, Api::getName));

        List<ApiUsage> perApi = counts.stream()
                .map(c -> new ApiUsage(c.getApiId(),
                        names.getOrDefault(c.getApiId(), "Unknown"), c.getRequestCount()))
                .toList();

        return new ConsumerAnalyticsResponse(total, ok, failed, limited, perApi);
    }
}

