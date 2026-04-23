package com.promoengine.evaluation.domain;

import com.promoengine.evaluation.dto.CartItemRequest;
import com.promoengine.evaluation.dto.EvaluationRequest;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
public class CartContext {

    private final UUID outletId;
    private final OffsetDateTime transactionTime;
    private final List<CartItemRequest> items;
    private final BigDecimal totalAmount;
    private final Map<String, Object> metadata;

    private CartContext(EvaluationRequest request) {
        this.outletId = request.getOutletId();
        this.transactionTime = request.getTransactionTime();
        this.items = request.getItems();
        this.metadata = request.getMetadata();
        
        this.totalAmount = items.stream()
                .map(CartItemRequest::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static CartContext from(EvaluationRequest request) {
        return new CartContext(request);
    }

    public Optional<CartItemRequest> findBySku(String sku) {
        return items.stream()
                .filter(item -> sku.equals(item.getSku()))
                .findFirst();
    }
}
