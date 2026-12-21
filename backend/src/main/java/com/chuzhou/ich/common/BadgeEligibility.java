package com.chuzhou.ich.common;

import com.chuzhou.ich.entity.Badge;

import java.time.LocalDateTime;

/**
 * 徽章发放资格判断，保持纯函数以便测试。
 */
public final class BadgeEligibility {

    private BadgeEligibility() {
    }

    public static boolean withinTime(Badge badge, LocalDateTime now) {
        if (badge == null || now == null) {
            return false;
        }
        if (badge.getStartTime() != null && now.isBefore(badge.getStartTime())) {
            return false;
        }
        if (badge.getEndTime() != null && now.isAfter(badge.getEndTime())) {
            return false;
        }
        return true;
    }

    public static boolean hasQuota(Badge badge) {
        if (badge == null || !Integer.valueOf(1).equals(badge.getLimited())) {
            return true;
        }
        int total = badge.getTotalQuantity() == null ? 0 : badge.getTotalQuantity();
        if (total <= 0) {
            return true;
        }
        int issued = badge.getIssuedQuantity() == null ? 0 : badge.getIssuedQuantity();
        return issued < total;
    }
}
