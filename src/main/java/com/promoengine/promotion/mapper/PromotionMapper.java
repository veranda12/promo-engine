package com.promoengine.promotion.mapper;

import com.promoengine.promotion.domain.PromotionCondition;
import com.promoengine.promotion.domain.PromotionReward;
import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.PromotionSchedule;
import com.promoengine.promotion.dto.CreatePromotionRequest;
import com.promoengine.promotion.dto.PromotionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PromotionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    PromotionRule toEntity(CreatePromotionRequest dto);

    PromotionResponse toResponse(PromotionRule entity);

    PromotionCondition mapCondition(CreatePromotionRequest.ConditionDto dto);
    CreatePromotionRequest.ConditionDto mapCondition(PromotionCondition entity);

    PromotionReward mapReward(CreatePromotionRequest.RewardDto dto);
    CreatePromotionRequest.RewardDto mapReward(PromotionReward entity);

    PromotionSchedule mapSchedule(CreatePromotionRequest.ScheduleDto dto);
    CreatePromotionRequest.ScheduleDto mapSchedule(PromotionSchedule entity);
}
