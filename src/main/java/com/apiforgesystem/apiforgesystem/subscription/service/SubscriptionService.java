package com.apiforgesystem.apiforgesystem.subscription.service;

import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.entity.ApiStatus;
import com.apiforgesystem.apiforgesystem.api.repository.ApiRepository;
import com.apiforgesystem.apiforgesystem.common.exception.AlreadySubscribedException;
import com.apiforgesystem.apiforgesystem.common.exception.ForbiddenOperationException;
import com.apiforgesystem.apiforgesystem.common.exception.InvalidRequestException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.subscription.dto.SubscriberResponse;
import com.apiforgesystem.apiforgesystem.subscription.dto.SubscriptionResponse;
import com.apiforgesystem.apiforgesystem.subscription.entity.Subscription;
import com.apiforgesystem.apiforgesystem.subscription.entity.SubscriptionStatus;
import com.apiforgesystem.apiforgesystem.subscription.repository.SubscriptionRepository;
import com.apiforgesystem.apiforgesystem.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private static final Set<String> SORTABLE = Set.of("createdAt");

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

    @Transactional(readOnly = true)
    public Page<SubscriptionResponse> listMySubscriptions(User consumer, Pageable pageable) {
        validateSort(pageable);
        return subscriptionRepository
                .findByConsumerWithApi(consumer.getId(), pageable)
                .map(this::toSubscriptionResponse);
    }

    @Transactional(readOnly = true)
    public Page<SubscriberResponse> listSubscribers(Long apiId, User owner, Pageable pageable) {
        validateSort(pageable);

        Api api = apiRepository.findById(apiId)
                .orElseThrow(() -> new ResourceNotFoundException("API not found"));

        if (!api.getOwner().getId().equals(owner.getId())) {
            throw new ForbiddenOperationException("You do not own this API");
        }

        return subscriptionRepository
                .findByApiIdWithConsumer(apiId, pageable)
                .map(this::toSubscriberResponse);
    }

    @Transactional
    public SubscriptionResponse revoke(Long subscriptionId, User owner) {
        Subscription subscription = subscriptionRepository
                .findByIdWithApiAndOwner(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (!subscription.getApi().getOwner().getId().equals(owner.getId())) {
            throw new ResourceNotFoundException("Subscription not found");
        }

        if (subscription.getStatus() == SubscriptionStatus.REVOKED) {
            return toSubscriptionResponse(subscription);
        }

        subscription.setStatus(SubscriptionStatus.REVOKED);
        subscription.setRevokedAt(LocalDateTime.now());

        return toSubscriptionResponse(subscription);
    }

    private void validateSort(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidRequestException("Cannot sort by: " + order.getProperty());
            }
        });
    }

    private SubscriptionResponse toSubscriptionResponse(Subscription s) {
        Api api = s.getApi();
        return new SubscriptionResponse(s.getId(), api.getId(), api.getName(), api.getSlug(),
                "/gateway/" + api.getSlug(), s.getStatus(), s.getCreatedAt());
    }

    private SubscriberResponse toSubscriberResponse(Subscription s) {
        return new SubscriberResponse(s.getId(), s.getConsumer().getUsername(),
                s.getStatus(), s.getCreatedAt(), s.getRevokedAt());
    }
}