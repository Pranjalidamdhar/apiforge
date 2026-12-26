package com.apiforgesystem.apiforgesystem.requestlogs.repository;


import com.apiforgesystem.apiforgesystem.requestlogs.entity.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestLogRepository
        extends JpaRepository<RequestLog, Long> {
}
