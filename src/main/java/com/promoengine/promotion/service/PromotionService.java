package com.promoengine.promotion.service;

import com.promoengine.outlet.domain.Outlet;
import com.promoengine.outlet.repository.OutletRepository;
import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.RuleStatus;
import com.promoengine.promotion.dto.CreatePromotionRequest;
import com.promoengine.promotion.dto.PromotionResponse;
import com.promoengine.promotion.mapper.PromotionMapper;
import com.promoengine.promotion.repository.PromotionRuleRepository;
import com.promoengine.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRuleRepository ruleRepository;
    private final OutletRepository outletRepository;
    private final PromotionMapper mapper;

    @Transactional
    public PromotionResponse createPromotion(CreatePromotionRequest request, UUID creatorId) {
        log.info("Creating new promotion rule: {}", request.getName());

        PromotionRule rule = mapper.toEntity(request);
        rule.setCreatedBy(creatorId);
        rule.setStatus(RuleStatus.DRAFT);

        // Manually link bidirectional relationships
        if (request.getConditions() != null) {
            request.getConditions().forEach(c -> rule.addCondition(mapper.mapCondition(c)));
        }
        if (request.getRewards() != null) {
            request.getRewards().forEach(r -> rule.addReward(mapper.mapReward(r)));
        }
        if (request.getSchedule() != null) {
            rule.setSchedule(mapper.mapSchedule(request.getSchedule()));
        }

        // Validate selected outlets exist
        if (!rule.isAllOutlets() && rule.getOutletMappings() != null && !rule.getOutletMappings().isEmpty()) {
            List<Outlet> foundOutlets = outletRepository.findAllById(rule.getOutletMappings());
            if (foundOutlets.size() != rule.getOutletMappings().size()) {
                log.warn("Some outlets mapped to the promotion do not exist.");
                // Depending on requirements, we can throw a BusinessException here
            }
        }

        PromotionRule savedRule = ruleRepository.save(rule);
        return mapper.toResponse(savedRule);
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> getAllPromotions() {
        // Return all promotions except ARCHIVED, ordered by priority
        List<RuleStatus> excludedStatuses = Arrays.asList(RuleStatus.ARCHIVED);
        return ruleRepository.findAll().stream()
                .filter(r -> !excludedStatuses.contains(r.getStatus()))
                .sorted(java.util.Comparator.comparing(PromotionRule::getPriority))
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PromotionResponse getPromotion(UUID id) {
        PromotionRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PromotionRule", id.toString()));
        return mapper.toResponse(rule);
    }

    @Transactional
    public PromotionResponse approvePromotion(UUID id, UUID approverId) {
        log.info("Approving promotion rule: {}", id);
        PromotionRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PromotionRule", id.toString()));

        // In a real app we'd check if status is PENDING_APPROVAL first.
        rule.setStatus(RuleStatus.ACTIVE);
        rule.setApprovedBy(approverId);
        
        // TODO: Publish event (PromotionApprovedEvent) so Cache Invalidator knows cache needs clearing

        return mapper.toResponse(ruleRepository.save(rule));
    }

    @Transactional
    public void deletePromotion(UUID id) {
        log.info("Deleting (archiving) promotion rule: {}", id);
        PromotionRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PromotionRule", id.toString()));
                
        rule.setStatus(RuleStatus.ARCHIVED);
        ruleRepository.save(rule);
    }
}
