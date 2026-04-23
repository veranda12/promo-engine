package com.promoengine.audit.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "evaluation_audit_logs")
@Getter
@Setter
public class EvaluationAuditLog {

    @Id
    @Column(updatable = false, nullable = false)
    private UUID id = UUID.randomUUID();

    @Column(name = "request_id", nullable = false)
    private String requestId;

    @Column(name = "outlet_id", nullable = false)
    private UUID outletId;

    @Column(name = "api_client_id")
    private UUID apiClientId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "request_payload", columnDefinition = "jsonb", nullable = false)
    private String requestPayload;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response_payload", columnDefinition = "jsonb", nullable = false)
    private String responsePayload;

    @Column(name = "rules_evaluated", nullable = false)
    private Integer rulesEvaluated = 0;

    @Column(name = "rules_applied", nullable = false)
    private Integer rulesApplied = 0;

    @Column(name = "total_discount", nullable = false)
    private BigDecimal totalDiscount = BigDecimal.ZERO;

    @Column(name = "duration_ms", nullable = false)
    private Long durationMs = 0L;

    @Column(nullable = false)
    private String status = "SUCCESS";

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "evaluated_at", nullable = false)
    private OffsetDateTime evaluatedAt = OffsetDateTime.now();
}
