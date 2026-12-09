package com.apiforgesystem.apiforgesystem.subscription.service;

import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.entity.ApiStatus;
import com.apiforgesystem.apiforgesystem.api.repository.ApiRepository;
import com.apiforgesystem.apiforgesystem.apiendpoint.dto.EndpointResponse;
import com.apiforgesystem.apiforgesystem.common.exception.AlreadySubscribedException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.subscription.dto.SubscriptionResponse;
import com.apiforgesystem.apiforgesystem.subscription.entity.Subscription;
import com.apiforgesystem.apiforgesystem.subscription.entity.SubscriptionStatus;
import com.apiforgesystem.apiforgesystem.subscription.repository.SubscriptionRepository;
import com.apiforgesystem.apiforgesystem.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.apiforgesystem.apiforgesystem.user.UserStatus.ACTIVE;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final ApiRepository apiRepository;

    @Transactional
    public SubscriptionResponse subscribe(Long apiId, User consumer) {
        Api api = apiRepository.findById(apiId)
                .filter(a -> a.getStatus() == ApiStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("API not found"));

        subscriptionRepository.findByConsumerIdAndApiId(consumer.getId(), apiId)
                .ifPresent(existing -> {
                    if (existing.getStatus() == SubscriptionStatus.REVOKED) {
                        throw new AlreadySubscribedException("Access to this API was revoked");
                    }
                    throw new AlreadySubscribedException("Already subscribed");
                });

        Subscription subscription = new Subscription();
        subscription.setConsumer(consumer);
        subscription.setApi(api);
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        Subscription saved = subscriptionRepository.save(subscription);

        return new SubscriptionResponse(saved.getId(), apiId, api.getName(), api.getSlug(),
                "/gateway/" + api.getSlug(), saved.getStatus(), saved.getCreatedAt());
    }

}
