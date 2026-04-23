package com.promoengine.evaluation.domain;

import com.promoengine.promotion.domain.PromotionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record EvaluationMatch(
    UUID promotionRuleId,
    String promotionName,
    PromotionType type,
    boolean isStackable,
    String stackGroup,
    int priority,
    BigDecimal estimatedDiscount,
    List<RewardDetail> rewards,
    List<String> matchedItemIds
) {}
