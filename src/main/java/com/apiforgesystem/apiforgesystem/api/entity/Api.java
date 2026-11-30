package com.apiforgesystem.apiforgesystem.api.entity;


import com.apiforgesystem.apiforgesystem.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Table(name = "apis")
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Api {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, unique = true, length = 100)
    private String slug;
    @Column(length = 500)
    private String description;
    @Column(name = "base_url", nullable = false, length = 255)
    private String baseUrl;
    @Column(name = "rate_limit_per_minute", nullable = false)
    private int rateLimitPerMinute;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApiStatus status = ApiStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;


}
