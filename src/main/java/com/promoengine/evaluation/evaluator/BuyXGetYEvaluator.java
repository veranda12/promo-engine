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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class BuyXGetYEvaluator implements PromotionEvaluator {

    @Override
    public boolean supports(PromotionType type) {
        return type == PromotionType.BUY_X_GET_Y;
    }

    @Override
    public PromotionType getType() {
        return PromotionType.BUY_X_GET_Y;
    }

    @Override
    public Optional<EvaluationMatch> evaluate(PromotionRule rule, CartContext cart) {
        
        // 1. Extract Conditions
        var skuCondition = rule.getConditions().stream()
                .filter(c -> c.getConditionType() == ConditionType.ITEM_SKU)
                .findFirst();
                
        var qtyCondition = rule.getConditions().stream()
                .filter(c -> c.getConditionType() == ConditionType.ITEM_QUANTITY)
                .findFirst();

        if (skuCondition.isEmpty() || qtyCondition.isEmpty()) {
            return Optional.empty(); // Malformed rule
        }

        // Clean up JSON array string like "[\"AYAM-GRG-001\"]" to get elements (simplified parsing for now)
        String rawValue = skuCondition.get().getValue().replace("[", "").replace("]", "").replace("\"", "");
        List<String> requiredSkus = Arrays.asList(rawValue.split(","));
        int requiredQty = Integer.parseInt(qtyCondition.get().getValue());

        // 2. Find matching items in cart
        List<CartItemRequest> matchingItems = cart.getItems().stream()
                .filter(item -> requiredSkus.contains(item.getSku()))
                .toList();

        // 3. Check total quantity
        int totalQtyInCart = matchingItems.stream()
                .mapToInt(CartItemRequest::getQuantity)
                .sum();

        if (totalQtyInCart < requiredQty) {
            return Optional.empty();
        }

        // 4. Calculate how many times it applies
        int timesApplicable = Math.min(
                totalQtyInCart / requiredQty,
                rule.getMaxUsagePerTransaction()
        );

        if (timesApplicable <= 0) return Optional.empty();

        // 5. Build Reward
        var reward = rule.getRewards().stream()
                .filter(r -> r.getRewardType() == RewardType.FREE_ITEM)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("BuyXGetY missing FREE_ITEM reward"));

        String freeItemSku = reward.getTargetItemSku();
        int freeItemQty = reward.getTargetItemQuantity() * timesApplicable;

        // 6. Check if free item is in cart
        Optional<CartItemRequest> freeItemInCart = cart.findBySku(freeItemSku);
        BigDecimal discountAmount = BigDecimal.ZERO;

        if (freeItemInCart.isPresent()) {
            CartItemRequest item = freeItemInCart.get();
            int discountQty = Math.min(freeItemQty, item.getQuantity());
            discountAmount = item.getUnitPrice().multiply(BigDecimal.valueOf(discountQty));
        }

        // 7. Return EvaluationMatch
        RewardDetail rewardDetail = new RewardDetail(
                RewardType.FREE_ITEM,
                reward.getValue(),
                freeItemSku,
                reward.getTargetItemName(),
                freeItemQty,
                discountAmount
        );

        List<String> matchedItemIds = matchingItems.stream()
                .map(CartItemRequest::getItemId)
                .toList();

        EvaluationMatch match = new EvaluationMatch(
                rule.getId(),
                rule.getName(),
                getType(),
                rule.isStackable(),
                rule.getStackGroup(),
                rule.getPriority(),
                discountAmount,
                List.of(rewardDetail),
                matchedItemIds
        );

        return Optional.of(match);
    }
}
