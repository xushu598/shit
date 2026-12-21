package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图谱关系（数字图谱的"边"）
 */
@Data
@TableName("graph_relation")
public class GraphRelation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 源节点类型 heritage/inheritor/region/category */
    private String sourceType;

    private Long sourceId;

    /** 目标节点类型 */
    private String targetType;

    private Long targetId;

    /** 关系类型 belongs_to/inherits/located_in */
    private String relationType;

    private String relationName;

    private Integer weight;

    private LocalDateTime createTime;

    private Integer deleted;
}
