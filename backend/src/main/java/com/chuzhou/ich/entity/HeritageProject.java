package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 非遗项目
 */
@Data
@TableName("heritage_project")
public class HeritageProject {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long categoryId;

    private Long regionId;

    /** 级别：国家级/省级/市级/县级 */
    private String level;

    /** 批次 */
    private String batch;

    /** 保护单位 */
    private String protectionUnit;

    private String description;

    private String coverImage;

    /** 状态 1上架 0下架 */
    private Integer status;

    private Integer viewCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
