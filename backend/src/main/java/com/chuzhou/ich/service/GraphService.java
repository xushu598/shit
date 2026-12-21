package com.chuzhou.ich.service;

import com.chuzhou.ich.po.GraphVO;

/**
 * 数字图谱服务
 */
public interface GraphService {

    /** 获取完整图谱数据（项目/传承人/地域/分类节点 + 关系边） */
    GraphVO getGraph();
}
