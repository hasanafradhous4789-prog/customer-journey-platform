package com.lexitech.customerjourney.repository;

import com.lexitech.customerjourney.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    boolean existsByIdempotencyKey(String idempotencyKey);
}