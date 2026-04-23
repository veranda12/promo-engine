package com.promoengine.evaluation.domain;

import java.util.UUID;

public record RejectedPromotion(
    EvaluationMatch match,
    String reason,
    UUID conflictWith
) {}
