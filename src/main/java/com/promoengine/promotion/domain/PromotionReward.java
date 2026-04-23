package com.promoengine.promotion.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "promotion_rewards")
@Getter
@Setter
public class PromotionReward {

    @Id
    @GeneratedValue
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_rule_id", nullable = false)
    private PromotionRule promotionRule;

    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type", nullable = false)
    private RewardType rewardType;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal value;

    @Column(name = "max_discount", precision = 15, scale = 2)
    private BigDecimal maxDiscount;

    @Column(name = "target_item_sku")
    private String targetItemSku;

    @Column(name = "target_item_name")
    private String targetItemName;

    @Column(name = "target_item_quantity")
    private Integer targetItemQuantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "applied_to", nullable = false)
    private AppliedTo appliedTo = AppliedTo.TRANSACTION;
}
