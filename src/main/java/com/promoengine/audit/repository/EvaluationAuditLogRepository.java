package com.promoengine.audit.repository;

import com.promoengine.audit.domain.EvaluationAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EvaluationAuditLogRepository extends JpaRepository<EvaluationAuditLog, UUID> {
}
