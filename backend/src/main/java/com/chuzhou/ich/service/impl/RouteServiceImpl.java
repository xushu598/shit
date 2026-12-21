package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuzhou.ich.entity.Badge;
import com.chuzhou.ich.entity.HeritageProject;
import com.chuzhou.ich.entity.Region;
import com.chuzhou.ich.entity.Route;
import com.chuzhou.ich.entity.RouteProgress;
import com.chuzhou.ich.entity.RouteStop;
import com.chuzhou.ich.entity.RouteTask;
import com.chuzhou.ich.entity.UserBadge;
import com.chuzhou.ich.exception.BusinessException;
import com.chuzhou.ich.mapper.BadgeMapper;
import com.chuzhou.ich.mapper.HeritageProjectMapper;
import com.chuzhou.ich.mapper.RegionMapper;
import com.chuzhou.ich.mapper.RouteMapper;
import com.chuzhou.ich.mapper.RouteProgressMapper;
import com.chuzhou.ich.mapper.RouteStopMapper;
import com.chuzhou.ich.mapper.RouteTaskMapper;
import com.chuzhou.ich.mapper.UserBadgeMapper;
import com.chuzhou.ich.po.RouteBadgeVO;
import com.chuzhou.ich.po.RouteProgressDTO;
import com.chuzhou.ich.po.RouteProgressResultVO;
import com.chuzhou.ich.po.RouteStopVO;
import com.chuzhou.ich.po.RouteTaskVO;
import com.chuzhou.ich.po.RouteVO;
import com.chuzhou.ich.po.UserBadgeVO;
import com.chuzhou.ich.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteServiceImpl extends ServiceImpl<RouteMapper, Route> implements RouteService {

    private final RouteStopMapper stopMapper;
    private final RouteTaskMapper taskMapper;
    private final RouteProgressMapper progressMapper;
    private final BadgeMapper badgeMapper;
    private final UserBadgeMapper userBadgeMapper;
    private final HeritageProjectMapper projectMapper;
    private final RegionMapper regionMapper;

    @Override
    public List<RouteVO> listPublished() {
        List<Route> routes = list(new LambdaQueryWrapper<Route>()
                .eq(Route::getStatus, 1)
                .orderByDesc(Route::getIsFeatured)
                .orderByAsc(Route::getSort));

        Map<Long, String> regionNames = regionMapper.selectList(null).stream()
                .collect(Collectors.toMap(Region::getId, Region::getName, (a, b) -> a));

        return routes.stream().map(route -> {
            RouteVO vo = new RouteVO();
            BeanUtils.copyProperties(route, vo);
            vo.setRegionName(regionNames.get(route.getRegionId()));
            List<RouteStop> stops = listStops(route.getId());
            vo.setStopCount(stops.size());
            vo.setBadges(listBadgeVos(route.getId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public RouteVO detail(Long routeId) {
        Route route = getOne(new LambdaQueryWrapper<Route>().eq(Route::getId, routeId));
        if (route == null) {
            throw new BusinessException(404, "路线不存在");
        }

        RouteVO vo = new RouteVO();
        BeanUtils.copyProperties(route, vo);
        Region region = regionMapper.selectList(new LambdaQueryWrapper<Region>()
                        .eq(Region::getId, route.getRegionId()))
                .stream().findFirst().orElse(null);
        vo.setRegionName(region != null ? region.getName() : null);

        List<RouteStop> stops = listStops(routeId);
        List<RouteTask> tasks = listTasks(routeId);
        Map<Long, List<RouteTask>> tasksByStop = tasks.stream()
                .collect(Collectors.groupingBy(RouteTask::getStopId));
        Map<Long, String> projectNames = projectMapper.selectList(null).stream()
                .collect(Collectors.toMap(HeritageProject::getId, HeritageProject::getName, (a, b) -> a));

        List<RouteStopVO> stopVos = stops.stream().map(stop -> {
            RouteStopVO stopVo = new RouteStopVO();
            BeanUtils.copyProperties(stop, stopVo);
            stopVo.setProjectName(projectNames.get(stop.getProjectId()));
            stopVo.setTasks(tasksByStop.getOrDefault(stop.getId(), Collections.emptyList())
                    .stream().map(task -> {
                        RouteTaskVO taskVo = new RouteTaskVO();
                        BeanUtils.copyProperties(task, taskVo);
                        taskVo.setRequired(task.getRequired() != null && task.getRequired() == 1);
                        return taskVo;
                    }).collect(Collectors.toList()));
            return stopVo;
        }).collect(Collectors.toList());

        vo.setStops(stopVos);
        vo.setStopCount(stopVos.size());
        vo.setBadges(listBadgeVos(routeId));
        return vo;
    }

    @Override
    public RouteProgressResultVO getProgress(Long userId, Long routeId) {
        Route route = getOne(new LambdaQueryWrapper<Route>().eq(Route::getId, routeId));
        if (route == null) {
            throw new BusinessException(404, "路线不存在");
        }

        List<RouteProgress> progressList = progressMapper.selectList(
                new LambdaQueryWrapper<RouteProgress>()
                        .eq(RouteProgress::getUserId, userId)
                        .eq(RouteProgress::getRouteId, routeId));
        Set<Long> completedTaskIds = progressList.stream()
                .map(RouteProgress::getTaskId)
                .collect(Collectors.toSet());
        Set<Long> completedStopIds = progressList.stream()
                .map(RouteProgress::getStopId)
                .collect(Collectors.toSet());
        List<RouteStop> requiredStops = listStops(routeId).stream()
                .filter(s -> s.getCompletable() == null || s.getCompletable() == 1)
                .collect(Collectors.toList());

        RouteProgressResultVO result = new RouteProgressResultVO();
        result.setTotalStops(requiredStops.size());
        result.setCompletedStops((int) requiredStops.stream()
                .filter(s -> completedStopIds.contains(s.getId()))
                .count());
        result.setCompletedTasks(completedTaskIds.size());
        result.setCompletedTaskIds(new ArrayList<>(completedTaskIds));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RouteProgressResultVO completeTask(Long userId, RouteProgressDTO dto) {
        Route route = getOne(new LambdaQueryWrapper<Route>().eq(Route::getId, dto.getRouteId()));
        if (route == null || route.getStatus() != 1) {
            throw new BusinessException(400, "路线不存在或未发布");
        }

        RouteStop stop = stopMapper.selectList(new LambdaQueryWrapper<RouteStop>()
                        .eq(RouteStop::getId, dto.getStopId()))
                .stream().findFirst().orElse(null);
        if (stop == null || !Objects.equals(stop.getRouteId(), dto.getRouteId())) {
            throw new BusinessException(400, "点位不属于该路线");
        }

        RouteTask task = taskMapper.selectList(new LambdaQueryWrapper<RouteTask>()
                        .eq(RouteTask::getId, dto.getTaskId()))
                .stream().findFirst().orElse(null);
        if (task == null || !Objects.equals(task.getRouteId(), dto.getRouteId())
                || !Objects.equals(task.getStopId(), dto.getStopId())) {
            throw new BusinessException(400, "任务不属于该路线或点位");
        }

        if ("QUIZ".equalsIgnoreCase(task.getTaskType())
                && !StringUtils.hasText(dto.getAnswer())) {
            throw new BusinessException(400, "该任务需要提交答案");
        }
        if ("QUIZ".equalsIgnoreCase(task.getTaskType())
                && !Objects.equals(task.getAnswer(), dto.getAnswer())) {
            throw new BusinessException(400, "答案不正确");
        }

        long duplicate = progressMapper.selectCount(new LambdaQueryWrapper<RouteProgress>()
                .eq(RouteProgress::getUserId, userId)
                .eq(RouteProgress::getTaskId, dto.getTaskId()));
        if (duplicate > 0) {
            throw new BusinessException(400, "该任务已完成，请勿重复提交");
        }

        RouteProgress progress = new RouteProgress();
        progress.setUserId(userId);
        progress.setRouteId(dto.getRouteId());
        progress.setStopId(dto.getStopId());
        progress.setTaskId(dto.getTaskId());
        progress.setProgressType(StringUtils.hasText(dto.getProgressType())
                ? dto.getProgressType() : "ONLINE_TASK");
        progress.setAnswer(dto.getAnswer());
        progressMapper.insert(progress);

        List<RouteStop> requiredStops = listStops(route.getId()).stream()
                .filter(s -> s.getCompletable() == null || s.getCompletable() == 1)
                .collect(Collectors.toList());
        Set<Long> completedStopIds = progressMapper.selectList(
                        new LambdaQueryWrapper<RouteProgress>()
                                .eq(RouteProgress::getUserId, userId)
                                .eq(RouteProgress::getRouteId, route.getId()))
                .stream().map(RouteProgress::getStopId).collect(Collectors.toSet());

        RouteProgressResultVO result = new RouteProgressResultVO();
        result.setTotalStops(requiredStops.size());
        result.setCompletedStops((int) requiredStops.stream()
                .filter(s -> completedStopIds.contains(s.getId())).count());
        result.setCompletedTasks(progressMapper.selectCount(
                new LambdaQueryWrapper<RouteProgress>()
                        .eq(RouteProgress::getUserId, userId)
                        .eq(RouteProgress::getRouteId, route.getId())).intValue());
        result.setCompletedTaskIds(progressMapper.selectList(
                        new LambdaQueryWrapper<RouteProgress>()
                                .eq(RouteProgress::getUserId, userId)
                                .eq(RouteProgress::getRouteId, route.getId()))
                .stream().map(RouteProgress::getTaskId).collect(Collectors.toList()));

        List<RouteBadgeVO> newlyEarned = awardRouteBadges(
                userId,
                route.getId(),
                result.getCompletedStops(),
                result.getTotalStops());
        result.setEarnedBadge(!newlyEarned.isEmpty());
        result.setNewlyEarnedBadges(newlyEarned);
        return result;
    }

    @Override
    public List<UserBadgeVO> myBadges(Long userId) {
        List<UserBadge> earned = userBadgeMapper.selectList(
                new LambdaQueryWrapper<UserBadge>()
                        .eq(UserBadge::getUserId, userId)
                        .orderByDesc(UserBadge::getEarnedTime));
        if (earned.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> badgeIds = earned.stream().map(UserBadge::getBadgeId).collect(Collectors.toSet());
        Map<Long, Badge> badges = badgeMapper.selectBatchIds(badgeIds).stream()
                .collect(Collectors.toMap(Badge::getId, Function.identity()));
        Map<Long, String> routeNames = list().stream()
                .collect(Collectors.toMap(Route::getId, Route::getName, (a, b) -> a));

        return earned.stream().map(item -> {
            Badge badge = badges.get(item.getBadgeId());
            if (badge == null) {
                return null;
            }
            UserBadgeVO vo = new UserBadgeVO();
            vo.setId(badge.getId());
            vo.setCode(badge.getCode());
            vo.setName(badge.getName());
            vo.setDescription(badge.getDescription());
            vo.setImage(badge.getImage());
            vo.setMaterial(badge.getMaterial());
            vo.setDesignStyle(badge.getDesignStyle());
            vo.setDesignDesc(badge.getDesignDesc());
            vo.setRarity(badge.getRarity());
            vo.setLimited(badge.getLimited());
            vo.setTotalQuantity(badge.getTotalQuantity());
            vo.setIssuedQuantity(badge.getIssuedQuantity());
            vo.setSerialPrefix(badge.getSerialPrefix());
            vo.setSerialNo(item.getSerialNo());
            vo.setStartTime(badge.getStartTime());
            vo.setEndTime(badge.getEndTime());
            vo.setRouteName(routeNames.get(badge.getRouteId()));
            vo.setEarnedTime(item.getEarnedTime());
            return vo;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private List<RouteStop> listStops(Long routeId) {
        return stopMapper.selectList(new LambdaQueryWrapper<RouteStop>()
                .eq(RouteStop::getRouteId, routeId)
                .eq(RouteStop::getStatus, 1)
                .orderByAsc(RouteStop::getStopOrder));
    }

    private List<RouteTask> listTasks(Long routeId) {
        return taskMapper.selectList(new LambdaQueryWrapper<RouteTask>()
                .eq(RouteTask::getRouteId, routeId)
                .eq(RouteTask::getStatus, 1)
                .orderByAsc(RouteTask::getSort));
    }

    private List<RouteBadgeVO> listBadgeVos(Long routeId) {
        return badgeMapper.selectList(new LambdaQueryWrapper<Badge>()
                        .eq(Badge::getRouteId, routeId)
                        .eq(Badge::getStatus, 1))
                .stream().map(badge -> {
                    RouteBadgeVO vo = new RouteBadgeVO();
                    vo.setId(badge.getId());
                    vo.setCode(badge.getCode());
                    vo.setName(badge.getName());
                    vo.setDescription(badge.getDescription());
                    vo.setImage(badge.getImage());
                    vo.setMaterial(badge.getMaterial());
                    vo.setDesignStyle(badge.getDesignStyle());
                    vo.setDesignDesc(badge.getDesignDesc());
                    vo.setRarity(badge.getRarity());
                    vo.setLimited(badge.getLimited());
                    vo.setTotalQuantity(badge.getTotalQuantity());
                    vo.setIssuedQuantity(badge.getIssuedQuantity());
                    vo.setSerialPrefix(badge.getSerialPrefix());
                    return vo;
                }).collect(Collectors.toList());
    }

    private List<RouteBadgeVO> awardRouteBadges(
            Long userId,
            Long routeId,
            int completedStops,
            int totalStops) {
        List<Badge> badges = badgeMapper.selectList(new LambdaQueryWrapper<Badge>()
                .eq(Badge::getRouteId, routeId)
                .eq(Badge::getStatus, 1));
        List<RouteBadgeVO> earned = new ArrayList<>();
        for (Badge badge : badges) {
            LocalDateTime now = LocalDateTime.now();
            if (badge.getStartTime() != null && now.isBefore(badge.getStartTime())) {
                continue;
            }
            if (badge.getEndTime() != null && now.isAfter(badge.getEndTime())) {
                continue;
            }

            boolean eligible = "ALL_REQUIRED".equalsIgnoreCase(badge.getUnlockType())
                    && totalStops > 0
                    && completedStops >= totalStops;
            if ("TASK_COUNT".equalsIgnoreCase(badge.getUnlockType())) {
                eligible = completedStops >= (badge.getUnlockValue() == null ? 0 : badge.getUnlockValue());
            }
            if (!eligible) {
                continue;
            }
            long exists = userBadgeMapper.selectCount(new LambdaQueryWrapper<UserBadge>()
                    .eq(UserBadge::getUserId, userId)
                    .eq(UserBadge::getBadgeId, badge.getId()));
            if (exists == 0) {
                int issued = badge.getIssuedQuantity() == null ? 0 : badge.getIssuedQuantity();
                int totalQuantity = badge.getTotalQuantity() == null ? 0 : badge.getTotalQuantity();
                if (Integer.valueOf(1).equals(badge.getLimited())
                        && totalQuantity > 0
                        && issued >= totalQuantity) {
                    continue;
                }

                UserBadge userBadge = new UserBadge();
                userBadge.setUserId(userId);
                userBadge.setBadgeId(badge.getId());
                userBadge.setEarnedTime(LocalDateTime.now());
                userBadge.setStatus(1);
                if (org.springframework.util.StringUtils.hasText(badge.getSerialPrefix())) {
                    int nextNo = issued + 1;
                    userBadge.setSerialNo(badge.getSerialPrefix() + String.format("%03d", nextNo));
                }
                userBadgeMapper.insert(userBadge);
                badge.setIssuedQuantity(issued + 1);
                badgeMapper.updateById(badge);

                RouteBadgeVO vo = new RouteBadgeVO();
                vo.setId(badge.getId());
                vo.setCode(badge.getCode());
                vo.setName(badge.getName());
                vo.setDescription(badge.getDescription());
                vo.setImage(badge.getImage());
                vo.setMaterial(badge.getMaterial());
                vo.setDesignStyle(badge.getDesignStyle());
                vo.setDesignDesc(badge.getDesignDesc());
                vo.setRarity(badge.getRarity());
                vo.setLimited(badge.getLimited());
                vo.setTotalQuantity(badge.getTotalQuantity());
                vo.setIssuedQuantity(badge.getIssuedQuantity());
                vo.setSerialPrefix(badge.getSerialPrefix());
                earned.add(vo);
            }
        }
        return earned;
    }
}
