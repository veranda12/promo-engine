package com.promoengine.promotion.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "promotion_schedules")
@Getter
@Setter
public class PromotionSchedule {

    @Id
    @GeneratedValue
    @Column(updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_rule_id", nullable = false)
    private PromotionRule promotionRule;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "active_days", nullable = false)
    private String activeDays = "MON,TUE,WED,THU,FRI,SAT,SUN";

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime = LocalTime.of(0, 0);

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime = LocalTime.of(23, 59, 59);

    @Column(nullable = false)
    private String timezone = "Asia/Jakarta";
}
