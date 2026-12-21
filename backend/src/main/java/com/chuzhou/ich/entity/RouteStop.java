package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 路线点位
 */
@Data
@TableName("route_stop")
public class RouteStop {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long routeId;

    private Integer stopOrder;

    private String name;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String coordinateSource;

    private String locationPrecision;

    private Long projectId;

    private String description;

    private String sourceUrl;

    private Integer completable;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
