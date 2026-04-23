package com.promoengine.evaluation.domain;

import com.promoengine.promotion.domain.RewardType;
import java.math.BigDecimal;

public record RewardDetail(
    RewardType rewardType,
    BigDecimal value,
    String targetItemSku,
    String targetItemName,
    Integer targetItemQuantity,
    BigDecimal calculatedDiscount
) {}
