package com.promoengine.promotion.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "promotion_conditions")
@Getter
@Setter
public class PromotionCondition {

    @Id
    @GeneratedValue
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_rule_id", nullable = false)
    private PromotionRule promotionRule;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_type", nullable = false)
    private ConditionType conditionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Operator operator;

    @Column(nullable = false)
    private String field;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String value;

    @Column(name = "logical_group", nullable = false)
    private String logicalGroup = "DEFAULT";

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
