package com.chuzhou.ich.po;

import lombok.Data;

/**
 * 图谱边
 */
@Data
public class GraphLinkVO {

    /** 源节点 id */
    private String source;

    /** 目标节点 id */
    private String target;

    /** 关系名称 */
    private String value;
}
