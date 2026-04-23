package com.promoengine.evaluation.service;

import com.promoengine.evaluation.domain.ConflictResult;
import com.promoengine.evaluation.domain.EvaluationMatch;
import com.promoengine.evaluation.domain.RejectedPromotion;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ConflictResolver {

    /**
     * Stage 4: RESOLVE
     * Solves conflicts between stackable and non-stackable promos to find the best deal.
     */
    public ConflictResult resolve(List<EvaluationMatch> eligiblePromos) {
        if (eligiblePromos.isEmpty()) {
            return new ConflictResult(List.of(), List.of());
        }

        // 1. Separate stackable and non-stackable
        List<EvaluationMatch> stackable = eligiblePromos.stream()
                .filter(EvaluationMatch::isStackable)
                .toList();

        List<EvaluationMatch> nonStackable = eligiblePromos.stream()
                .filter(p -> !p.isStackable())
                .sorted(Comparator.comparingInt(EvaluationMatch::priority)) // Lower number = higher priority
                .toList();

        // 2. Find best non-stackable
        EvaluationMatch bestNonStackable = nonStackable.isEmpty() ? null : nonStackable.get(0);
        BigDecimal nonStackableBenefit = bestNonStackable != null ? bestNonStackable.estimatedDiscount() : BigDecimal.ZERO;

        // 3. Calculate total benefit of all stackables
        BigDecimal totalStackableBenefit = stackable.stream()
                .map(EvaluationMatch::estimatedDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<RejectedPromotion> rejected = new ArrayList<>();

        // 4. Decision Matrix
        if (bestNonStackable == null) {
            // Only stackables
            return new ConflictResult(stackable, rejected);
        }

        if (stackable.isEmpty()) {
            // Only non-stackables, apply best one, reject others
            for (int i = 1; i < nonStackable.size(); i++) {
                rejected.add(new RejectedPromotion(nonStackable.get(i), "LOWER_PRIORITY", bestNonStackable.promotionRuleId()));
            }
            return new ConflictResult(List.of(bestNonStackable), rejected);
        }

        // Compare best deal
        if (totalStackableBenefit.compareTo(nonStackableBenefit) >= 0) {
            // Stackables win
            for (EvaluationMatch match : nonStackable) {
                rejected.add(new RejectedPromotion(match, "STACKABLE_COMBINATION_BETTER", null));
            }
            return new ConflictResult(stackable, rejected);
        } else {
            // Non-stackable wins
            for (int i = 1; i < nonStackable.size(); i++) {
                rejected.add(new RejectedPromotion(nonStackable.get(i), "LOWER_PRIORITY", bestNonStackable.promotionRuleId()));
            }
            for (EvaluationMatch match : stackable) {
                rejected.add(new RejectedPromotion(match, "NON_STACKABLE_BETTER", bestNonStackable.promotionRuleId()));
            }
            return new ConflictResult(List.of(bestNonStackable), rejected);
        }
    }
}
