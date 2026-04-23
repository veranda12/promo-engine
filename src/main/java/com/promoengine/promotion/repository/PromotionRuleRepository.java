package com.promoengine.promotion.repository;

import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.RuleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PromotionRuleRepository extends JpaRepository<PromotionRule, UUID> {
    List<PromotionRule> findByStatusOrderByPriorityAsc(RuleStatus status);
}
