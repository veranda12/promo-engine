package com.promoengine.evaluation.domain;

import java.math.BigDecimal;
import java.util.List;

public record AppliedPromotion(
    EvaluationMatch match,
    BigDecimal finalDiscountAmount,
    List<RewardDetail> finalRewards
) {}
