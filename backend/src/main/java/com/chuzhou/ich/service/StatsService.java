package com.chuzhou.ich.service;

import com.chuzhou.ich.po.DashboardVO;

/**
 * 数据看板服务
 */
public interface StatsService {

    /** 获取看板全部统计数据 */
    DashboardVO dashboard();
}
