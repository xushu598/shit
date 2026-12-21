package com.chuzhou.ich.controller;

import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.entity.Badge;
import com.chuzhou.ich.entity.UserBadge;
import com.chuzhou.ich.entity.Route;
import com.chuzhou.ich.entity.User;
import com.chuzhou.ich.mapper.BadgeMapper;
import com.chuzhou.ich.mapper.UserBadgeMapper;
import com.chuzhou.ich.mapper.UserMapper;
import com.chuzhou.ich.po.UserBadgeVO;
import com.chuzhou.ich.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户徽章接口
 */
@RestController
@RequestMapping("/api/badges")
@RequiredArgsConstructor
public class BadgeController {

    private final RouteService routeService;
    private final BadgeMapper badgeMapper;
    private final UserBadgeMapper userBadgeMapper;
    private final UserMapper userMapper;

    @GetMapping("/mine")
    public Result<List<UserBadgeVO>> mine() {
        return Result.success(routeService.myBadges(UserContext.getUserId()));
    }

    @GetMapping("/collection")
    public Result<Map<String, Object>> collection() {
        Long userId = UserContext.getUserId();
        List<Badge> all = badgeMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Badge>()
                        .eq(Badge::getStatus, 1)
                        .orderByAsc(Badge::getId));
        List<UserBadge> owned = userBadgeMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserBadge>()
                        .eq(UserBadge::getUserId, userId)
                        .eq(UserBadge::getStatus, 1));
        Set<Long> ownedIds = owned.stream().map(UserBadge::getBadgeId).collect(Collectors.toSet());
        Map<Long, String> routeNames = routeService.list().stream()
                .collect(Collectors.toMap(Route::getId, Route::getName, (a, b) -> a));

        List<UserBadgeVO> items = all.stream().map(badge -> {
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
            vo.setStartTime(badge.getStartTime());
            vo.setEndTime(badge.getEndTime());
            vo.setRouteName(routeNames.get(badge.getRouteId()));
            vo.setEarned(ownedIds.contains(badge.getId()));
            owned.stream()
                    .filter(item -> item.getBadgeId().equals(badge.getId()))
                    .findFirst()
                    .ifPresent(item -> {
                        vo.setSerialNo(item.getSerialNo());
                        vo.setEarnedTime(item.getEarnedTime());
                    });
            return vo;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("total", all.size());
        result.put("earned", ownedIds.size());
        User user = userMapper.selectById(userId);
        int points = user != null && user.getPoints() != null ? user.getPoints() : 0;
        int level = points / 50 + 1;
        result.put("points", points);
        result.put("level", level);
        return Result.success(result);
    }
}
