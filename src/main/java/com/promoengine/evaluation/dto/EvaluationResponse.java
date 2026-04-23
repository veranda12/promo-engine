package com.promoengine.evaluation.dto;

import com.promoengine.promotion.domain.PromotionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class EvaluationResponse {
    
    private boolean success;
    private String requestId;
    private OffsetDateTime timestamp;
    private EvaluationData data;

    @Data
    @Builder
    public static class EvaluationData {
        private BigDecimal originalAmount;
        private BigDecimal totalDiscount;
        private BigDecimal finalAmount;
        private List<AppliedPromotionResponse> appliedPromotions;
        private List<RejectedPromotionResponse> rejectedPromotions;
        private EvaluationSummary summary;
    }

    @Data
    @Builder
    public static class AppliedPromotionResponse {
        private UUID promotionId;
        private String promotionName;
        private PromotionType promotionType;
        private BigDecimal discountAmount;
        private List<RewardDetailResponse> rewards;
        private List<String> appliedToItems;
    }

    @Data
    @Builder
    public static class RejectedPromotionResponse {
        private UUID promotionId;
        private String promotionName;
        private String reason;
        private BigDecimal potentialDiscount;
    }

    @Data
    @Builder
    public static class RewardDetailResponse {
        private String type;
        private BigDecimal value;
        private String itemSku;
        private String itemName;
        private Integer quantity;
    }

    @Data
    @Builder
    public static class EvaluationSummary {
        private int totalPromotionsEvaluated;
        private int totalPromotionsApplied;
        private int totalPromotionsRejected;
        private long evaluationDurationMs;
    }
}
