package com.promoengine.evaluation.evaluator;

import com.promoengine.evaluation.domain.CartContext;
import com.promoengine.evaluation.domain.EvaluationMatch;
import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.PromotionType;

import java.util.Optional;

public interface PromotionEvaluator {
    
    /**
     * Checks if this evaluator supports the given promotion type
     */
    boolean supports(PromotionType type);
    
    /**
     * Evaluates if the cart meets the promotion conditions
     * @return EvaluationMatch with details, or empty if not matched
     */
    Optional<EvaluationMatch> evaluate(PromotionRule rule, CartContext cart);
    
    /**
     * Returns the promotion type this evaluator handles
     */
    PromotionType getType();
}
