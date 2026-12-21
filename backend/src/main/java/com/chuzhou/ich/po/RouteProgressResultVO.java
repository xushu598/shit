package com.chuzhou.ich.po;

import lombok.Data;

import java.util.List;

/**
 * 任务完成结果
 */
@Data
public class RouteProgressResultVO {

    private Integer completedStops;

    private Integer totalStops;

    private Integer completedTasks;

    private List<Long> completedTaskIds;

    private Boolean earnedBadge;

    private List<RouteBadgeVO> newlyEarnedBadges;
}
