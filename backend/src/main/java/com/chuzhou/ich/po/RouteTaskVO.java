package com.chuzhou.ich.po;

import lombok.Data;

/**
 * 路线任务展示对象
 */
@Data
public class RouteTaskVO {

    private Long id;

    private Long routeId;

    private Long stopId;

    private String title;

    private String taskType;

    private String content;

    private String options;

    private Boolean required;

    private Boolean completed;
}
