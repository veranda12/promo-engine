package com.promoengine.promotion.dto;

import com.promoengine.promotion.domain.AppliedTo;
import com.promoengine.promotion.domain.ConditionType;
import com.promoengine.promotion.domain.Operator;
import com.promoengine.promotion.domain.PromotionType;
import com.promoengine.promotion.domain.RewardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
public class CreatePromotionRequest {

    @NotBlank
    private String name;
    private String description;

    @NotNull
    private PromotionType promotionType;

    private Integer priority = 100;
    private boolean stackable = false;
    private String stackGroup;
    private boolean allOutlets = false;
    private Integer maxUsagePerTransaction = 1;
    
    private List<ConditionDto> conditions;
    private List<RewardDto> rewards;
    private ScheduleDto schedule;
    private Set<UUID> outletIds;

    @Data
    public static class ConditionDto {
        @NotNull private ConditionType conditionType;
        @NotNull private Operator operator;
        @NotBlank private String field;
        @NotBlank private String value;
        private String logicalGroup = "DEFAULT";
        private Integer sortOrder = 0;
    }

    @Data
    public static class RewardDto {
        @NotNull private RewardType rewardType;
        @NotNull private BigDecimal value;
        private BigDecimal maxDiscount;
        private String targetItemSku;
        private String targetItemName;
        private Integer targetItemQuantity;
        private AppliedTo appliedTo = AppliedTo.TRANSACTION;
    }

    @Data
    public static class ScheduleDto {
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate endDate;
        private String activeDays = "MON,TUE,WED,THU,FRI,SAT,SUN";
        private LocalTime startTime = LocalTime.of(0, 0);
        private LocalTime endTime = LocalTime.of(23, 59, 59);
        private String timezone = "Asia/Jakarta";
    }
}
