package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 酒店推荐
 */
@Data
@TableName("hotel")
public class Hotel {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long regionId;

    private Long routeId;

    private Long stopId;

    private String address;

    private String coverImage;

    private BigDecimal priceMin;

    private BigDecimal priceMax;

    private String phone;

    private String description;

    private String sourceUrl;

    private Integer status;

    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
