package com.chuzhou.ich.service.impl;

import com.chuzhou.ich.entity.*;
import com.chuzhou.ich.mapper.*;
import com.chuzhou.ich.po.DashboardVO;
import com.chuzhou.ich.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据看板服务实现（内存聚合，适用于数据量在万级以内的场景）
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final HeritageProjectMapper projectMapper;
    private final InheritorMapper inheritorMapper;
    private final RegionMapper regionMapper;
    private final CategoryMapper categoryMapper;
    private final RouteMapper routeMapper;
    private final BadgeMapper badgeMapper;
    private final QuestionMapper questionMapper;
    private final UserMapper userMapper;

    @Override
    public DashboardVO dashboard() {
        List<HeritageProject> projects = projectMapper.selectList(null);
        List<Inheritor> inheritors = inheritorMapper.selectList(null);
        List<Region> regions = regionMapper.selectList(null);
        List<Category> categories = categoryMapper.selectList(null);
        List<Route> routes = routeMapper.selectList(null);
        List<Badge> badges = badgeMapper.selectList(null);
        List<Question> questions = questionMapper.selectList(null);
        List<User> users = userMapper.selectList(null);

        Map<Long, String> categoryNames = categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<Long, String> regionNames = regions.stream()
                .collect(Collectors.toMap(Region::getId, Region::getName));

        DashboardVO vo = new DashboardVO();

        // 概览
        Map<String, Long> overview = new LinkedHashMap<>();
        overview.put("project", (long) projects.size());
        overview.put("inheritor", (long) inheritors.size());
        overview.put("route", (long) routes.size());
        overview.put("badge", (long) badges.size());
        overview.put("question", (long) questions.size());
        overview.put("user", (long) users.size());
        vo.setOverview(overview);

        // 项目按分类分布
        vo.setProjectByCategory(groupBy(projects, p -> categoryNames.getOrDefault(p.getCategoryId(), "未分类")));

        // 项目按级别分布
        vo.setProjectByLevel(groupBy(projects, p -> p.getLevel() != null ? p.getLevel() : "未分级"));

        // 项目按地域分布
        vo.setProjectByRegion(groupBy(projects, p -> regionNames.getOrDefault(p.getRegionId(), "未标注")));

        // 积分榜（前10）
        vo.setPointsRank(users.stream()
                .filter(u -> u.getPoints() != null)
                .sorted((a, b) -> b.getPoints().compareTo(a.getPoints()))
                .limit(10)
                .map(u -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", u.getNickname() != null ? u.getNickname() : u.getUsername());
                    m.put("points", u.getPoints());
                    return m;
                })
                .collect(Collectors.toList()));

        return vo;
    }

    private List<Map<String, Object>> groupBy(List<HeritageProject> projects, java.util.function.Function<HeritageProject, String> keyFn) {
        Map<String, Long> grouped = projects.stream()
                .collect(Collectors.groupingBy(keyFn, LinkedHashMap::new, Collectors.counting()));
        return grouped.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", e.getKey());
                    m.put("value", e.getValue());
                    return m;
                })
                .collect(Collectors.toList());
    }

}
