package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 路线任务
 */
@Data
@TableName("route_task")
public class RouteTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long routeId;

    private Long stopId;

    private String title;

    private String taskType;

    private String content;

    private String options;

    private String answer;

    private Integer required;

    private Integer sort;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
