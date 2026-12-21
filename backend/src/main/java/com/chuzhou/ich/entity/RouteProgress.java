package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 路线任务完成进度
 */
@Data
@TableName("route_progress")
public class RouteProgress {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long routeId;

    private Long stopId;

    private Long taskId;

    private String progressType;

    private String answer;

    private LocalDateTime createTime;

    private Integer deleted;
}
