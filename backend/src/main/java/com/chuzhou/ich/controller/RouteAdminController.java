package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.Badge;
import com.chuzhou.ich.entity.Route;
import com.chuzhou.ich.entity.RouteStop;
import com.chuzhou.ich.entity.RouteTask;
import com.chuzhou.ich.mapper.BadgeMapper;
import com.chuzhou.ich.mapper.RouteStopMapper;
import com.chuzhou.ich.mapper.RouteTaskMapper;
import com.chuzhou.ich.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 主题路线、点位、任务和徽章管理接口
 */
@RestController
@RequestMapping("/api/admin/routes")
@RequiredArgsConstructor
public class RouteAdminController {

    private final RouteService routeService;
    private final RouteStopMapper stopMapper;
    private final RouteTaskMapper taskMapper;
    private final BadgeMapper badgeMapper;

    @GetMapping("/list")
    public Result<List<Route>> list() {
        return Result.success(routeService.list());
    }

    @GetMapping("/{id}")
    public Result<Route> get(@PathVariable Long id) {
        return Result.success(routeService.getOne(
                new LambdaQueryWrapper<Route>().eq(Route::getId, id)));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Route route) {
        routeService.saveOrUpdate(route);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Route route) {
        routeService.updateById(route);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        routeService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}/stops")
    public Result<List<RouteStop>> stops(@PathVariable Long id) {
        return Result.success(stopMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RouteStop>()
                        .eq(RouteStop::getRouteId, id)
                        .orderByAsc(RouteStop::getStopOrder)));
    }

    @PostMapping("/stops")
    public Result<Void> saveStop(@RequestBody RouteStop stop) {
        stopMapper.insert(stop);
        return Result.success();
    }

    @PutMapping("/stops")
    public Result<Void> updateStop(@RequestBody RouteStop stop) {
        stopMapper.updateById(stop);
        return Result.success();
    }

    @DeleteMapping("/stops/{stopId}")
    public Result<Void> deleteStop(@PathVariable Long stopId) {
        stopMapper.deleteById(stopId);
        return Result.success();
    }

    @GetMapping("/{id}/tasks")
    public Result<List<RouteTask>> tasks(@PathVariable Long id) {
        return Result.success(taskMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RouteTask>()
                        .eq(RouteTask::getRouteId, id)
                        .orderByAsc(RouteTask::getSort)));
    }

    @PostMapping("/tasks")
    public Result<Void> saveTask(@RequestBody RouteTask task) {
        taskMapper.insert(task);
        return Result.success();
    }

    @PutMapping("/tasks")
    public Result<Void> updateTask(@RequestBody RouteTask task) {
        taskMapper.updateById(task);
        return Result.success();
    }

    @DeleteMapping("/tasks/{taskId}")
    public Result<Void> deleteTask(@PathVariable Long taskId) {
        taskMapper.deleteById(taskId);
        return Result.success();
    }

    @GetMapping("/badges")
    public Result<List<Badge>> badges() {
        return Result.success(badgeMapper.selectList(null));
    }

    @PostMapping("/badges")
    public Result<Void> saveBadge(@RequestBody Badge badge) {
        badgeMapper.insert(badge);
        return Result.success();
    }

    @PutMapping("/badges")
    public Result<Void> updateBadge(@RequestBody Badge badge) {
        badgeMapper.updateById(badge);
        return Result.success();
    }

    @DeleteMapping("/badges/{badgeId}")
    public Result<Void> deleteBadge(@PathVariable Long badgeId) {
        badgeMapper.deleteById(badgeId);
        return Result.success();
    }
}
