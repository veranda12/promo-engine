package com.promoengine.evaluation.evaluator;

import com.promoengine.evaluation.domain.CartContext;
import com.promoengine.evaluation.domain.EvaluationMatch;
import com.promoengine.evaluation.domain.RewardDetail;
import com.promoengine.evaluation.dto.CartItemRequest;
import com.promoengine.promotion.domain.ConditionType;
import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.PromotionType;
import com.promoengine.promotion.domain.RewardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class PercentageDiscountEvaluator implements PromotionEvaluator {

    @Override
    public boolean supports(PromotionType type) {
        return type == PromotionType.PERCENTAGE_DISCOUNT;
    }

    @Override
    public PromotionType getType() {
        return PromotionType.PERCENTAGE_DISCOUNT;
    }

    @Override
    public Optional<EvaluationMatch> evaluate(PromotionRule rule, CartContext cart) {
        
        // 1. Determine eligible items based on conditions
        List<CartItemRequest> eligibleItems;
        
        var categoryCondition = rule.getConditions().stream()
                .filter(c -> c.getConditionType() == ConditionType.ITEM_CATEGORY)
                .findFirst();

        if (categoryCondition.isPresent()) {
            String rawValue = categoryCondition.get().getValue().replace("[", "").replace("]", "").replace("\"", "");
            List<String> requiredCategories = Arrays.asList(rawValue.split(","));
            
            eligibleItems = cart.getItems().stream()
                    .filter(item -> item.getCategory() != null && requiredCategories.contains(item.getCategory()))
                    .toList();
        } else {
            // Apply to all items
            eligibleItems = cart.getItems();
        }

        if (eligibleItems.isEmpty()) {
            return Optional.empty();
        }

        // 2. Calculate subtotal of eligible items
        BigDecimal eligibleSubtotal = eligibleItems.stream()
                .map(CartItemRequest::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. Get reward
        var reward = rule.getRewards().stream()
                .filter(r -> r.getRewardType() == RewardType.PERCENTAGE_DISCOUNT)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("PercentageDiscount missing PERCENTAGE_DISCOUNT reward"));

        BigDecimal percentage = reward.getValue(); // e.g., 20.00
        BigDecimal maxDiscount = reward.getMaxDiscount();

        // 4. Calculate raw discount
        BigDecimal multiplier = percentage.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal actualDiscount = eligibleSubtotal.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

        // 5. Apply max discount cap
        if (maxDiscount != null && maxDiscount.compareTo(BigDecimal.ZERO) > 0) {
            actualDiscount = actualDiscount.min(maxDiscount);
        }

        // 6. Return match
        RewardDetail rewardDetail = new RewardDetail(
                RewardType.PERCENTAGE_DISCOUNT,
                percentage,
                null,
                null,
                null,
                actualDiscount
        );

        List<String> matchedItemIds = eligibleItems.stream()
                .map(CartItemRequest::getItemId)
                .toList();

        EvaluationMatch match = new EvaluationMatch(
                rule.getId(),
                rule.getName(),
                getType(),
                rule.isStackable(),
                rule.getStackGroup(),
                rule.getPriority(),
                actualDiscount,
                List.of(rewardDetail),
                matchedItemIds
        );

        return Optional.of(match);
    }
}
