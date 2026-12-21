package com.chuzhou.ich.common;

import com.chuzhou.ich.entity.Badge;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BadgeEligibilityTest {

    @Test
    void withinTimeRejectsBeforeStartAndAfterEnd() {
        Badge badge = new Badge();
        badge.setStartTime(LocalDateTime.of(2026, 10, 1, 0, 0));
        badge.setEndTime(LocalDateTime.of(2026, 12, 31, 23, 59));

        assertFalse(BadgeEligibility.withinTime(badge, LocalDateTime.of(2026, 9, 30, 23, 59)));
        assertTrue(BadgeEligibility.withinTime(badge, LocalDateTime.of(2026, 11, 1, 12, 0)));
        assertFalse(BadgeEligibility.withinTime(badge, LocalDateTime.of(2027, 1, 1, 0, 0)));
    }

    @Test
    void hasQuotaRespectsLimitedIssuedCount() {
        Badge unlimited = new Badge();
        unlimited.setLimited(0);
        assertTrue(BadgeEligibility.hasQuota(unlimited));

        Badge limited = new Badge();
        limited.setLimited(1);
        limited.setTotalQuantity(100);
        limited.setIssuedQuantity(99);
        assertTrue(BadgeEligibility.hasQuota(limited));

        limited.setIssuedQuantity(100);
        assertFalse(BadgeEligibility.hasQuota(limited));
    }
}
