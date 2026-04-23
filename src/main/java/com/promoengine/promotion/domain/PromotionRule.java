package com.promoengine.promotion.domain;

import com.promoengine.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "promotion_rules")
@Getter
@Setter
public class PromotionRule extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "promotion_type", nullable = false)
    private PromotionType promotionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleStatus status = RuleStatus.DRAFT;

    @Column(nullable = false)
    private Integer priority = 100;

    @Column(nullable = false)
    private boolean stackable = false;

    @Column(name = "stack_group")
    private String stackGroup;

    @Column(name = "all_outlets", nullable = false)
    private boolean allOutlets = false;

    @Column(name = "max_usage_per_transaction", nullable = false)
    private Integer maxUsagePerTransaction = 1;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Version
    @Column(nullable = false)
    private Integer version = 1;

    @OneToMany(mappedBy = "promotionRule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<PromotionCondition> conditions = new ArrayList<>();

    @OneToMany(mappedBy = "promotionRule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PromotionReward> rewards = new ArrayList<>();

    @OneToOne(mappedBy = "promotionRule", cascade = CascadeType.ALL, orphanRemoval = true)
    private PromotionSchedule schedule;

    // Collection for Outlet Mappings
    @ElementCollection
    @CollectionTable(name = "promotion_outlet_mappings", joinColumns = @JoinColumn(name = "promotion_rule_id"))
    @Column(name = "outlet_id")
    private Set<UUID> outletMappings = new HashSet<>();
    
    // Helper methods to maintain bidirectional relationship
    public void addCondition(PromotionCondition condition) {
        conditions.add(condition);
        condition.setPromotionRule(this);
    }
    
    public void addReward(PromotionReward reward) {
        rewards.add(reward);
        reward.setPromotionRule(this);
    }
    
    public void setSchedule(PromotionSchedule schedule) {
        this.schedule = schedule;
        if (schedule != null) {
            schedule.setPromotionRule(this);
        }
    }
}
