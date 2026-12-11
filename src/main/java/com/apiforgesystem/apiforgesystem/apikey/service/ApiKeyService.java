package com.apiforgesystem.apiforgesystem.apikey.service;

import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.apikey.dto.ApiKeyCreatedResponse;
import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKey;
import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKeyStatus;
import com.apiforgesystem.apiforgesystem.apikey.repository.ApiKeyRepository;
import com.apiforgesystem.apiforgesystem.common.exception.ForbiddenOperationException;
import com.apiforgesystem.apiforgesystem.common.exception.KeyLimitExceededException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.subscription.entity.Subscription;
import com.apiforgesystem.apiforgesystem.subscription.entity.SubscriptionStatus;
import com.apiforgesystem.apiforgesystem.subscription.repository.SubscriptionRepository;
import com.apiforgesystem.apiforgesystem.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private static final int MAX_ACTIVE_KEYS = 5;

    private final ApiKeyRepository apiKeyRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ApiKeyGenerator generator;

    @Transactional
    public ApiKeyCreatedResponse createKey(Long subscriptionId, User consumer) {

        Subscription subscription = subscriptionRepository.findByIdWithApi(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (!subscription.getConsumer().getId().equals(consumer.getId())) {
            throw new ResourceNotFoundException("Subscription not found");
        }

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ForbiddenOperationException("Subscription is not active");
        }

        if (apiKeyRepository.countBySubscriptionIdAndStatus(subscriptionId, ApiKeyStatus.ACTIVE)
                >= MAX_ACTIVE_KEYS) {
            throw new KeyLimitExceededException("Maximum 5 active API keys per subscription");
        }

        String plain = generator.generate();

        ApiKey apiKey = new ApiKey();
        apiKey.setSubscription(subscription);
        apiKey.setKeyHash(generator.hash(plain));
        apiKey.setKeyPrefix(generator.prefix(plain));
        apiKey.setStatus(ApiKeyStatus.ACTIVE);

        ApiKey saved = apiKeyRepository.save(apiKey);

        return new ApiKeyCreatedResponse(saved.getId(), plain, saved.getKeyPrefix(),
                saved.getStatus(), saved.getCreatedAt(), subscriptionId);
    }
}
