package com.apiforgesystem.apiforgesystem.api.repository;

import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.entity.ApiStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ApiRepository extends JpaRepository<Api,Long> {
    boolean existsBySlug(String slug);
    @Query(value = "SELECT a FROM Api a JOIN FETCH a.owner WHERE a.status = :status",
            countQuery = "SELECT COUNT(a) FROM Api a WHERE a.status = :status")
    Page<Api> findByStatusWithOwner(@Param("status") ApiStatus status, Pageable pageable);

    @Query("SELECT a FROM Api a JOIN FETCH a.owner WHERE a.id = :id")
    Optional<Api> findByIdWithOwner(@Param("id") Long id);

}