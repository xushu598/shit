package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数字徽章
 */
@Data
@TableName("badge")
public class Badge {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String name;

    private String description;

    private String image;

    private String material;

    private String designStyle;

    private String designDesc;

    private String rarity;

    private Integer limited;

    private Integer totalQuantity;

    private Integer issuedQuantity;

    private String serialPrefix;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long routeId;

    private String unlockType;

    private Integer unlockValue;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
