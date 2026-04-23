package com.promoengine.evaluation.service;

import com.promoengine.evaluation.domain.AppliedPromotion;
import com.promoengine.evaluation.domain.CalculationResult;
import com.promoengine.evaluation.domain.CartContext;
import com.promoengine.evaluation.domain.EvaluationMatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class RewardCalculator {

    /**
     * Stage 5 & 6: CALCULATE & VALIDATE
     * Computes the final discount amounts and ensures we don't discount more than the cart value.
     */
    public CalculationResult calculate(List<EvaluationMatch> resolvedPromos, CartContext cart) {
        BigDecimal totalDiscount = BigDecimal.ZERO;
        List<AppliedPromotion> appliedPromotions = new ArrayList<>();
        
        BigDecimal remainingCartValue = cart.getTotalAmount();

        for (EvaluationMatch promo : resolvedPromos) {
            // Take the estimated discount from the evaluator
            BigDecimal promoDiscount = promo.estimatedDiscount();
            
            // Safety cap: individual discount cannot exceed remaining cart value
            if (promoDiscount.compareTo(remainingCartValue) > 0) {
                log.warn("Capping discount for promo {} from {} to {}", promo.promotionRuleId(), promoDiscount, remainingCartValue);
                promoDiscount = remainingCartValue;
            }

            remainingCartValue = remainingCartValue.subtract(promoDiscount);
            totalDiscount = totalDiscount.add(promoDiscount);

            appliedPromotions.add(new AppliedPromotion(
                    promo,
                    promoDiscount,
                    promo.rewards()
            ));
        }

        // Final sanity check
        if (totalDiscount.compareTo(cart.getTotalAmount()) > 0) {
            totalDiscount = cart.getTotalAmount(); // Hard cap
        }

        return new CalculationResult(totalDiscount, appliedPromotions);
    }
}
