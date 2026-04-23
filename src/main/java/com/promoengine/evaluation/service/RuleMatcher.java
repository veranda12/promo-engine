package com.promoengine.evaluation.service;

import com.promoengine.evaluation.domain.CartContext;
import com.promoengine.evaluation.domain.EvaluationMatch;
import com.promoengine.evaluation.evaluator.EvaluatorRegistry;
import com.promoengine.evaluation.evaluator.PromotionEvaluator;
import com.promoengine.promotion.domain.PromotionRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleMatcher {

    private final EvaluatorRegistry evaluatorRegistry;

    /**
     * Stage 3: MATCH
     * Iterates through pre-filtered rules and passes them to their respective Evaluators.
     */
    public List<EvaluationMatch> match(List<PromotionRule> filteredRules, CartContext cart) {
        List<EvaluationMatch> successfulMatches = new ArrayList<>();

        for (PromotionRule rule : filteredRules) {
            try {
                PromotionEvaluator evaluator = evaluatorRegistry.getEvaluator(rule.getPromotionType());
                
                Optional<EvaluationMatch> match = evaluator.evaluate(rule, cart);
                match.ifPresent(successfulMatches::add);
                
            } catch (Exception e) {
                // If one rule fails (e.g. corrupted data), we log and continue to next rule.
                // We do NOT want a single bad rule to fail the entire checkout process.
                log.error("Failed to evaluate rule ID {}: {}", rule.getId(), e.getMessage(), e);
            }
        }

        return successfulMatches;
    }
}
