package com.apiforgesystem.apiforgesystem.analytics.service;


import com.apiforgesystem.apiforgesystem.analytics.dto.*;
import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.repository.ApiRepository;
import com.apiforgesystem.apiforgesystem.common.exception.ForbiddenOperationException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.requestlogs.repository.ApiRequestCount;
import com.apiforgesystem.apiforgesystem.requestlogs.repository.ConsumerRequestCount;
import com.apiforgesystem.apiforgesystem.requestlogs.repository.RequestLogRepository;
import com.apiforgesystem.apiforgesystem.user.User;
import com.apiforgesystem.apiforgesystem.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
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
    private final UserRepository userRepository;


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

    @Transactional(readOnly = true)
    public OwnerAnalyticsResponse ownerSummary(Long apiId, User owner, int days) {

        Api api = apiRepository.findById(apiId)
                .orElseThrow(() -> new ResourceNotFoundException("API not found"));

        if (!api.getOwner().getId().equals(owner.getId())) {
            throw new ForbiddenOperationException("You do not own this API");
        }

        int safeDays = Math.min(Math.max(days, 1), 90);
        LocalDateTime since = LocalDateTime.now().minusDays(safeDays);

        Object[] row = requestLogRepository.summaryForApi(apiId, since).get(0);
        long total = ((Number) row[0]).longValue();
        long ok = ((Number) row[1]).longValue();
        long failed = ((Number) row[2]).longValue();
        long limited = ((Number) row[3]).longValue();
        double avgMs = ((Number) row[4]).doubleValue();

        List<ConsumerRequestCount> counts =
                requestLogRepository.getRequestCountsByConsumer(apiId, since);

        Map<Long, String> names = userRepository
                .findAllById(counts.stream().map(ConsumerRequestCount::getConsumerId).toList())
                .stream().collect(Collectors.toMap(User::getId, User::getUsername));

        List<ConsumerUsage> perConsumer = counts.stream()
                .map(c -> new ConsumerUsage(c.getConsumerId(),
                        names.getOrDefault(c.getConsumerId(), "Unknown"), c.getRequestCount()))
                .toList();

        return new OwnerAnalyticsResponse(api.getId(), api.getName(), total, ok, failed,
                limited, Math.round(avgMs * 100.0) / 100.0, perConsumer);
    }

    @Transactional(readOnly = true)
    public PlatformAnalyticsResponse platformSummary(int days) {
        int safeDays = Math.min(Math.max(days, 1), 90);
        LocalDateTime since = LocalDateTime.now().minusDays(safeDays);

        Object[] row = requestLogRepository.summaryForPlatform(since).get(0);
        long total = ((Number) row[0]).longValue();
        long ok = ((Number) row[1]).longValue();
        long failed = ((Number) row[2]).longValue();
        long limited = ((Number) row[3]).longValue();

        List<ApiRequestCount> top =
                requestLogRepository.getTopApis(since, PageRequest.of(0, 5));

        Map<Long, String> names = apiRepository
                .findAllById(top.stream().map(ApiRequestCount::getApiId).toList())
                .stream().collect(Collectors.toMap(Api::getId, Api::getName));

        List<ApiUsage> topApis = top.stream()
                .map(c -> new ApiUsage(c.getApiId(),
                        names.getOrDefault(c.getApiId(), "Unknown"), c.getRequestCount()))
                .toList();

        return new PlatformAnalyticsResponse(total, ok, failed, limited,
                userRepository.count(), apiRepository.count(), topApis);
    }
}

