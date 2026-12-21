package com.chuzhou.ich.po;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 数据看板统计 VO
 */
@Data
public class DashboardVO {

    /** 概览计数 */
    private Map<String, Long> overview;

    /** 项目按分类分布 [{name, value}] */
    private List<Map<String, Object>> projectByCategory;

    /** 项目按级别分布 [{name, value}] */
    private List<Map<String, Object>> projectByLevel;

    /** 项目按地域分布 [{name, value}] */
    private List<Map<String, Object>> projectByRegion;

    /** 积分榜 [{name, points}] */
    private List<Map<String, Object>> pointsRank;
}
