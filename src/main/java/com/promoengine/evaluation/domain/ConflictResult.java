package com.promoengine.evaluation.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ConflictResult(
    List<EvaluationMatch> applied,
    List<RejectedPromotion> rejected
) {}
