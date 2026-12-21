package com.chuzhou.ich.po;

import lombok.Data;

/**
 * 图谱节点
 */
@Data
public class GraphNodeVO {

    /** 唯一标识，如 heritage_1 */
    private String id;

    /** 显示名称 */
    private String name;

    /** 节点分类索引 0非遗项目 1传承人 2地域 3分类 */
    private Integer category;

    /** 节点大小（按关联度计算） */
    private Integer symbolSize;
}
