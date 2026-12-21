package com.chuzhou.ich.po;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 图谱数据
 */
@Data
public class GraphVO {

    /** 节点分类定义（ECharts categories） */
    private List<Map<String, String>> categories;

    /** 节点列表 */
    private List<GraphNodeVO> nodes;

    /** 边列表 */
    private List<GraphLinkVO> links;
}
