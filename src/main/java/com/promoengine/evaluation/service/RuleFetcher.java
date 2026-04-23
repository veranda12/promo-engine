package com.promoengine.evaluation.service;

import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.RuleStatus;
import com.promoengine.promotion.repository.PromotionRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleFetcher {

    private final PromotionRuleRepository ruleRepository;

    /**
     * Stage 1: FETCH
     * Retrieves all ACTIVE promotion rules that potentially apply to this outlet.
     * Note: In MVP, we fetch from DB. Later this will be cached in Redis.
     */
    @Transactional(readOnly = true)
    public List<PromotionRule> fetchActiveRules(UUID outletId) {
        log.debug("Fetching active rules for outlet: {}", outletId);
        
        // Eager load rules ordered by priority.
        // We fetch all active rules and do memory filtering for outlet mapping
        // to simplify cache invalidation later.
        List<PromotionRule> activeRules = ruleRepository.findByStatusOrderByPriorityAsc(RuleStatus.ACTIVE);
        
        // Filter out rules that are bound to specific outlets but don't include our target outlet
        return activeRules.stream()
                .filter(rule -> rule.isAllOutlets() || 
                       (rule.getOutletMappings() != null && rule.getOutletMappings().contains(outletId)))
                .toList();
    }
}
