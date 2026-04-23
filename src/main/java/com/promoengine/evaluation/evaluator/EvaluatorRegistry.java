package com.promoengine.evaluation.evaluator;

import com.promoengine.promotion.domain.PromotionType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class EvaluatorRegistry {
    
    private final Map<PromotionType, PromotionEvaluator> evaluators;
    
    // Spring auto-discovers all components implementing PromotionEvaluator
    public EvaluatorRegistry(List<PromotionEvaluator> evaluatorList) {
        this.evaluators = evaluatorList.stream()
            .collect(Collectors.toMap(
                PromotionEvaluator::getType,
                Function.identity()
            ));
    }
    
    public PromotionEvaluator getEvaluator(PromotionType type) {
        PromotionEvaluator evaluator = evaluators.get(type);
        if (evaluator == null) {
            throw new IllegalArgumentException("Unsupported promotion type: " + type);
        }
        return evaluator;
    }
}
