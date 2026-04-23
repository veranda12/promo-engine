package com.promoengine.evaluation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class EvaluationRequest {

    @NotNull
    private UUID outletId;

    @NotNull
    private OffsetDateTime transactionTime;

    @NotEmpty
    @Valid
    private List<CartItemRequest> items;

    private Map<String, Object> metadata;
}
