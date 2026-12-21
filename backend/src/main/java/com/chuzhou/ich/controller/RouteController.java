package com.chuzhou.ich.controller;

import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.po.RouteProgressDTO;
import com.chuzhou.ich.po.RouteProgressResultVO;
import com.chuzhou.ich.po.RouteVO;
import com.chuzhou.ich.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 主题路线公共接口（小程序端）
 */
@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @GetMapping
    public Result<List<RouteVO>> list() {
        return Result.success(routeService.listPublished());
    }

    @GetMapping("/{id}")
    public Result<RouteVO> detail(@PathVariable Long id) {
        return Result.success(routeService.detail(id));
    }

    @GetMapping("/{id}/progress")
    public Result<RouteProgressResultVO> progress(@PathVariable Long id) {
        return Result.success(routeService.getProgress(UserContext.getUserId(), id));
    }

    @PostMapping("/{id}/progress")
    public Result<RouteProgressResultVO> complete(
            @PathVariable Long id,
            @Valid @RequestBody RouteProgressDTO dto) {
        dto.setRouteId(id);
        return Result.success("任务完成", routeService.completeTask(UserContext.getUserId(), dto));
    }
}
