package com.promoengine.audit.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.promoengine.audit.domain.EvaluationAuditLog;
import com.promoengine.audit.repository.EvaluationAuditLogRepository;
import com.promoengine.evaluation.dto.EvaluationRequest;
import com.promoengine.evaluation.dto.EvaluationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationAuditService {

    private final EvaluationAuditLogRepository auditRepository;

    private final ObjectMapper objectMapper;

    @Async
    public void logEvaluation(EvaluationRequest request, EvaluationResponse response, UUID apiClientId) {
        try {
            log.debug("Async Audit Logging started for request: {}", response.getRequestId());
            
            EvaluationAuditLog auditLog = new EvaluationAuditLog();
            auditLog.setRequestId(response.getRequestId());
            auditLog.setOutletId(request.getOutletId());
            auditLog.setApiClientId(apiClientId);

            auditLog.setRequestPayload(objectMapper.writeValueAsString(request));
            auditLog.setResponsePayload(objectMapper.writeValueAsString(response));

            if (response.getData() != null && response.getData().getSummary() != null) {
                var summary = response.getData().getSummary();
                auditLog.setRulesEvaluated(summary.getTotalPromotionsEvaluated());
                auditLog.setRulesApplied(summary.getTotalPromotionsApplied());
                auditLog.setDurationMs(summary.getEvaluationDurationMs());
                auditLog.setTotalDiscount(response.getData().getTotalDiscount());
            }
            
            if (!response.isSuccess()) {
                auditLog.setStatus("ERROR");
            }
            
            auditRepository.save(auditLog);
            log.debug("Audit Log successfully saved.");
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize audit log payload to JSON", e);
        } catch (Exception e) {
            log.error("Failed to save audit log", e);
        }
    }
}
