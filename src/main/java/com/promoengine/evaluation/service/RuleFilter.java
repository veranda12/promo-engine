package com.promoengine.evaluation.service;

import com.promoengine.promotion.domain.PromotionRule;
import com.promoengine.promotion.domain.PromotionSchedule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Service
public class RuleFilter {

    /**
     * Stage 2: FILTER
     * Pre-filters rules based on schedule validity against the transaction time.
     */
    public List<PromotionRule> filter(List<PromotionRule> rules, OffsetDateTime transactionTime) {
        return rules.stream()
                .filter(rule -> isScheduleValid(rule.getSchedule(), transactionTime))
                .toList();
    }

    private boolean isScheduleValid(PromotionSchedule schedule, OffsetDateTime transactionTime) {
        if (schedule == null) {
            return false;
        }

        // Convert transaction time to rule's local timezone
        ZoneId ruleZone = ZoneId.of(schedule.getTimezone());
        var localDateTime = transactionTime.atZoneSameInstant(ruleZone).toLocalDateTime();
        
        LocalDate txDate = localDateTime.toLocalDate();
        LocalTime txTime = localDateTime.toLocalTime();
        
        // 1. Check Date Range
        if (txDate.isBefore(schedule.getStartDate()) || txDate.isAfter(schedule.getEndDate())) {
            return false;
        }

        // 2. Check Day of Week (e.g. MON,TUE)
        String dayOfWeekStr = localDateTime.getDayOfWeek().name().substring(0, 3); // "MONDAY" -> "MON"
        if (schedule.getActiveDays() == null || !schedule.getActiveDays().contains(dayOfWeekStr)) {
            return false;
        }

        // 3. Check Time Range
        if (txTime.isBefore(schedule.getStartTime()) || txTime.isAfter(schedule.getEndTime())) {
            return false;
        }

        return true;
    }
}
