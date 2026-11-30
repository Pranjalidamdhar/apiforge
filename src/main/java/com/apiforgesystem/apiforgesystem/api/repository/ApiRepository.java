package com.apiforgesystem.apiforgesystem.api.repository;

import com.apiforgesystem.apiforgesystem.api.entity.Api;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiRepository extends JpaRepository<Api,Long> {
    boolean existsBySlug(String slug);
}