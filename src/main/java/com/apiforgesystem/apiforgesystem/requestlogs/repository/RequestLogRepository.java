package com.apiforgesystem.apiforgesystem.requestlogs.repository;


import com.apiforgesystem.apiforgesystem.requestlogs.entity.RequestLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RequestLogRepository
        extends JpaRepository<RequestLog, Long> {

    @Query("""
    SELECT COUNT(r),
           COALESCE(SUM(CASE WHEN r.statusCode < 400 THEN 1 ELSE 0 END), 0),
           COALESCE(SUM(CASE WHEN r.statusCode >= 400 THEN 1 ELSE 0 END), 0),
           COALESCE(SUM(CASE WHEN r.rateLimited = true THEN 1 ELSE 0 END), 0)
    FROM RequestLog r
    WHERE r.consumerId = :consumerId AND r.createdAt >= :since
""")
    List<Object[]> summaryForConsumer(@Param("consumerId") Long consumerId,
                                      @Param("since") LocalDateTime since);


    @Query("""
    SELECT r.apiId AS apiId, COUNT(r) AS requestCount
    FROM RequestLog r
    WHERE r.consumerId = :consumerId AND r.createdAt >= :since
    GROUP BY r.apiId
""")
    List<ApiRequestCount> getRequestCountsByApi(@Param("consumerId") Long consumerId,
                                                @Param("since") LocalDateTime since);

    @Query("""
    SELECT COUNT(r),
           COALESCE(SUM(CASE WHEN r.statusCode < 400 THEN 1 ELSE 0 END), 0),
           COALESCE(SUM(CASE WHEN r.statusCode >= 400 THEN 1 ELSE 0 END), 0),
           COALESCE(SUM(CASE WHEN r.rateLimited = true THEN 1 ELSE 0 END), 0),
           COALESCE(AVG(r.responseTimeMs), 0.0)
    FROM RequestLog r
    WHERE r.apiId = :apiId AND r.createdAt >= :since
""")
    List<Object[]> summaryForApi(@Param("apiId") Long apiId,
                                 @Param("since") LocalDateTime since);

    @Query("""
    SELECT r.consumerId AS consumerId, COUNT(r) AS requestCount
    FROM RequestLog r
    WHERE r.apiId = :apiId AND r.createdAt >= :since
    GROUP BY r.consumerId
    ORDER BY COUNT(r) DESC
""")
    List<ConsumerRequestCount> getRequestCountsByConsumer(@Param("apiId") Long apiId, @Param("since") LocalDateTime since);

    @Query("""
    SELECT COUNT(r),
           COALESCE(SUM(CASE WHEN r.statusCode < 400 THEN 1 ELSE 0 END), 0),
           COALESCE(SUM(CASE WHEN r.statusCode >= 400 THEN 1 ELSE 0 END), 0),
           COALESCE(SUM(CASE WHEN r.rateLimited = true THEN 1 ELSE 0 END), 0)
    FROM RequestLog r
    WHERE r.createdAt >= :since
""")
    List<Object[]> summaryForPlatform(@Param("since") LocalDateTime since);

    @Query("""
    SELECT r.apiId AS apiId, COUNT(r) AS requestCount
    FROM RequestLog r
    WHERE r.createdAt >= :since
    GROUP BY r.apiId
    ORDER BY COUNT(r) DESC
""")
    List<ApiRequestCount> getTopApis(@Param("since") LocalDateTime since, Pageable pageable);
}