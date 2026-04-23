package com.promoengine.evaluation.evaluator;

import com.promoengine.evaluation.domain.CartContext;
import com.promoengine.evaluation.domain.EvaluationMatch;
import com.promoengine.evaluation.domain.RewardDetail;
import com.promoengine.promotion.domain.ConditionType;
import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.PromotionType;
import com.promoengine.promotion.domain.RewardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class MinimumPurchaseEvaluator implements PromotionEvaluator {

    @Override
    public boolean supports(PromotionType type) {
        return type == PromotionType.MINIMUM_PURCHASE;
    }

    @Override
    public PromotionType getType() {
        return PromotionType.MINIMUM_PURCHASE;
    }

    @Override
    public Optional<EvaluationMatch> evaluate(PromotionRule rule, CartContext cart) {
        
        // 1. Get minimum amount condition
        var condition = rule.getConditions().stream()
                .filter(c -> c.getConditionType() == ConditionType.MINIMUM_AMOUNT)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("MinPurchase missing MINIMUM_AMOUNT condition"));

        BigDecimal minAmount = new BigDecimal(condition.getValue());

        // 2. Check cart total
        if (cart.getTotalAmount().compareTo(minAmount) < 0) {
            return Optional.empty();
        }

        // 3. Get reward (usually FIXED_DISCOUNT)
        var reward = rule.getRewards().isEmpty() ? null : rule.getRewards().get(0);
        if (reward == null || reward.getRewardType() != RewardType.FIXED_DISCOUNT) {
            // For MVP we assume fixed discount, could expand to percentage
            return Optional.empty(); 
        }

        BigDecimal discountAmount = reward.getValue();
        
        // 4. Safety: cannot exceed cart total
        discountAmount = discountAmount.min(cart.getTotalAmount());

        // 5. Build match
        RewardDetail rewardDetail = new RewardDetail(
                RewardType.FIXED_DISCOUNT,
                discountAmount,
                null,
                null,
                null,
                discountAmount
        );

        EvaluationMatch match = new EvaluationMatch(
                rule.getId(),
                rule.getName(),
                getType(),
                rule.isStackable(),
                rule.getStackGroup(),
                rule.getPriority(),
                discountAmount,
                List.of(rewardDetail),
                List.of() // Applies to entire transaction, not specific items
        );

        return Optional.of(match);
    }
}
