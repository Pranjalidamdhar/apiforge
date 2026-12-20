package com.apiforgesystem.apiforgesystem.apikey.repository;

import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKey;
import com.apiforgesystem.apiforgesystem.apikey.entity.ApiKeyStatus;
import com.apiforgesystem.apiforgesystem.subscription.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey,Long> {
    Optional<ApiKey> findByKeyHash(String keyHash);
    long countBySubscriptionIdAndStatus(Long subscriptionId, ApiKeyStatus status);

    @Query(value = "SELECT k FROM ApiKey k JOIN FETCH k.subscription s JOIN FETCH s.api " +
            "WHERE s.consumer.id = :consumerId",
            countQuery = "SELECT COUNT(k) FROM ApiKey k WHERE k.subscription.consumer.id = :consumerId")
    Page<ApiKey> findByConsumerWithApi(@Param("consumerId") Long consumerId, Pageable pageable);

    @Query("SELECT k FROM ApiKey k JOIN FETCH k.subscription s JOIN FETCH s.api WHERE k.id = :id")
    Optional<ApiKey> findByIdWithSubscriptionAndApi(@Param("id") Long id);


    @Query("""
        SELECT ak
        FROM ApiKey ak
        JOIN FETCH ak.subscription s
        JOIN FETCH s.api a
        JOIN FETCH s.consumer c
        WHERE ak.keyHash = :keyHash
    """)
    Optional<ApiKey> findByKeyHashWithSubscription(
            @Param("keyHash") String keyHash
    );

   }



