package com.chuzhou.ich.po;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 路线点位展示对象
 */
@Data
public class RouteStopVO {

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

    private String projectName;

    private String description;

    private String sourceUrl;

    private List<RouteTaskVO> tasks;
}
