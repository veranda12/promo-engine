package com.promoengine.evaluation.controller;

import com.promoengine.audit.service.EvaluationAuditService;
import com.promoengine.evaluation.dto.EvaluationRequest;
import com.promoengine.evaluation.dto.EvaluationResponse;
import com.promoengine.evaluation.service.EvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final EvaluationAuditService auditService;

    @PostMapping("/check")
    public ResponseEntity<EvaluationResponse> evaluateCart(
            @RequestHeader(value = "X-Request-Id", required = false) String requestIdHeader,
            @Valid @RequestBody EvaluationRequest request) {
            
        String requestId = (requestIdHeader != null) ? requestIdHeader : "REQ-" + UUID.randomUUID();
        log.info("Received evaluation request {} for outlet {}", requestId, request.getOutletId());

        EvaluationResponse response = evaluationService.evaluate(request, requestId);

        UUID apiClientId = null;
        if (SecurityContextHolder.getContext().getAuthentication() != null && 
            SecurityContextHolder.getContext().getAuthentication().getPrincipal() instanceof UUID) {
            apiClientId = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        }

        auditService.logEvaluation(request, response, apiClientId);

        return ResponseEntity.ok(response);
    }
}
