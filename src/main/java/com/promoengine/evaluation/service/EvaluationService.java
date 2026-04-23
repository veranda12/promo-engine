package com.promoengine.evaluation.service;

import com.promoengine.evaluation.domain.*;
import com.promoengine.evaluation.dto.EvaluationRequest;
import com.promoengine.evaluation.dto.EvaluationResponse;
import com.promoengine.promotion.domain.PromotionRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final RuleFetcher ruleFetcher;
    private final RuleFilter ruleFilter;
    private final RuleMatcher ruleMatcher;
    private final ConflictResolver conflictResolver;
    private final RewardCalculator rewardCalculator;

    public EvaluationResponse evaluate(EvaluationRequest request, String requestId) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        // 1. Context Build
        CartContext cart = CartContext.from(request);

        // 2. Fetch
        List<PromotionRule> activeRules = ruleFetcher.fetchActiveRules(request.getOutletId());

        // 3. Filter
        List<PromotionRule> filteredRules = ruleFilter.filter(activeRules, request.getTransactionTime());

        // 4. Match
        List<EvaluationMatch> matchedRules = ruleMatcher.match(filteredRules, cart);

        // 5. Resolve Conflicts
        ConflictResult conflictResult = conflictResolver.resolve(matchedRules);

        // 6. Calculate & Validate
        CalculationResult calcResult = rewardCalculator.calculate(conflictResult.applied(), cart);

        stopWatch.stop();

        // 7. Map to Response
        return buildResponse(request, requestId, calcResult, conflictResult.rejected(), stopWatch.getTotalTimeMillis());
    }

    private EvaluationResponse buildResponse(EvaluationRequest request, String requestId, 
                                             CalculationResult calcResult, 
                                             List<RejectedPromotion> rejected, 
                                             long durationMs) {

        CartContext cart = CartContext.from(request);
        
        var appliedDto = calcResult.appliedPromotions().stream().map(ap -> 
            EvaluationResponse.AppliedPromotionResponse.builder()
                .promotionId(ap.match().promotionRuleId())
                .promotionName(ap.match().promotionName())
                .promotionType(ap.match().type())
                .discountAmount(ap.finalDiscountAmount())
                .appliedToItems(ap.match().matchedItemIds())
                .rewards(ap.finalRewards().stream().map(r -> 
                    EvaluationResponse.RewardDetailResponse.builder()
                        .type(r.rewardType().name())
                        .value(r.value())
                        .itemSku(r.targetItemSku())
                        .itemName(r.targetItemName())
                        .quantity(r.targetItemQuantity())
                        .build()
                ).collect(Collectors.toList()))
                .build()
        ).collect(Collectors.toList());

        var rejectedDto = rejected.stream().map(rp -> 
            EvaluationResponse.RejectedPromotionResponse.builder()
                .promotionId(rp.match().promotionRuleId())
                .promotionName(rp.match().promotionName())
                .reason(rp.reason())
                .potentialDiscount(rp.match().estimatedDiscount())
                .build()
        ).collect(Collectors.toList());

        var summary = EvaluationResponse.EvaluationSummary.builder()
                .totalPromotionsEvaluated(appliedDto.size() + rejectedDto.size())
                .totalPromotionsApplied(appliedDto.size())
                .totalPromotionsRejected(rejectedDto.size())
                .evaluationDurationMs(durationMs)
                .build();

        var data = EvaluationResponse.EvaluationData.builder()
                .originalAmount(cart.getTotalAmount())
                .totalDiscount(calcResult.totalDiscount())
                .finalAmount(cart.getTotalAmount().subtract(calcResult.totalDiscount()))
                .appliedPromotions(appliedDto)
                .rejectedPromotions(rejectedDto)
                .summary(summary)
                .build();

        return EvaluationResponse.builder()
                .success(true)
                .requestId(requestId)
                .timestamp(java.time.OffsetDateTime.now())
                .data(data)
                .build();
    }
}
