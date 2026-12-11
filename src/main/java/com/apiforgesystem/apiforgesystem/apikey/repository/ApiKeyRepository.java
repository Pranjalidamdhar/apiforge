package com.apiforgesystem.apiforgesystem.apikey.repository;

import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKey;
import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKeyStatus;
import com.apiforgesystem.apiforgesystem.subscription.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey,Long> {
    Optional<ApiKey> findByKeyHash(String keyHash);
    long countBySubscriptionIdAndStatus(Long subscriptionId, ApiKeyStatus status);

   }
