package com.promoengine.promotion.dto;

import com.promoengine.promotion.domain.RuleStatus;
import com.promoengine.promotion.domain.PromotionType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
public class PromotionResponse extends CreatePromotionRequest {
    private UUID id;
    private RuleStatus status;
    private UUID createdBy;
    private UUID approvedBy;
    private Integer version;
}
