package com.chuzhou.ich.po;

import lombok.Data;

import java.util.List;

/**
 * 路线详情展示对象
 */
@Data
public class RouteVO {

    private Long id;

    private String code;

    private String name;

    private String theme;

    private String description;

    private String coverImage;

    private String regionName;

    private Integer stopCount;

    private Integer isFeatured;

    private List<RouteBadgeVO> badges;

    private List<RouteStopVO> stops;
}
