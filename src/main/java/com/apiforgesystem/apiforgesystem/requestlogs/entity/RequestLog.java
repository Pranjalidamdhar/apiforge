package com.apiforgesystem.apiforgesystem.requestlogs.entity;

import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

    @Entity
    @Table(
            name = "request_logs",
            indexes = {
                    @Index(name = "idx_request_logs_created_at",
                            columnList = "created_at"),
                    @Index(name = "idx_request_logs_api_id",
                            columnList = "api_id")
            }
    )
    @Getter
    @Setter
    @NoArgsConstructor
    public class RequestLog {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "api_id", nullable = false)
        private Long apiId;

        @Column(name = "api_key_id", nullable = false)
        private Long apiKeyId;

        @Column(name = "endpoint_id")
        private Long endpointId;

        @Enumerated(EnumType.STRING)
        @Column(name = "http_method", nullable = false)
        private HttpMethodType method;

        @Column(name = "path", nullable = false)
        private String path;

        @Column(name = "status_code", nullable = false)
        private Integer statusCode;

        @Column(name = "response_time_ms", nullable = false)
        private Long responseTimeMs;

        @Column(name = "consumer_id", nullable = false)
        private Long consumerId;

        @Column(name = "rate_limited", nullable = false)
        private boolean rateLimited;

        @Column(name = "created_at", nullable = false)
        private LocalDateTime createdAt;

        @PrePersist
        protected void onCreate() {
            createdAt = LocalDateTime.now();
        }
    }
