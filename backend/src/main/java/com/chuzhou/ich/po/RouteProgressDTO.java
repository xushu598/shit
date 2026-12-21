package com.chuzhou.ich.po;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 路线任务完成请求
 */
@Data
public class RouteProgressDTO {

    @NotNull
    private Long routeId;

    @NotNull
    private Long stopId;

    @NotNull
    private Long taskId;

    private String answer;

    private String progressType;
}
