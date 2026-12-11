package com.apiforgesystem.apiforgesystem.subscription.repository;

import com.apiforgesystem.apiforgesystem.subscription.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByConsumerIdAndApiId(Long consumerId, Long apiId);

    @Query(value = "SELECT s FROM Subscription s JOIN FETCH s.api a JOIN FETCH a.owner WHERE s.consumer.id = :consumerId",
            countQuery = "SELECT COUNT(s) FROM Subscription s WHERE s.consumer.id = :consumerId")
    Page<Subscription> findByConsumerWithApi(@Param("consumerId") Long consumerId, Pageable pageable);

    @Query(value = "SELECT s FROM Subscription s JOIN FETCH s.consumer WHERE s.api.id = :apiId",
            countQuery = "SELECT COUNT(s) FROM Subscription s WHERE s.api.id = :apiId")
    Page<Subscription> findByApiIdWithConsumer(@Param("apiId") Long apiId, Pageable pageable);

    @Query("SELECT s FROM Subscription s JOIN FETCH s.api a JOIN FETCH a.owner WHERE s.id = :id")
    Optional<Subscription> findByIdWithApiAndOwner(@Param("id") Long id);

    @Query("SELECT s FROM Subscription s JOIN FETCH s.api WHERE s.id = :id")
    Optional<Subscription> findByIdWithApi(@Param("id") Long id);

}