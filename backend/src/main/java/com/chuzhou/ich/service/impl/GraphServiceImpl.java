package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.entity.*;
import com.chuzhou.ich.mapper.*;
import com.chuzhou.ich.po.GraphLinkVO;
import com.chuzhou.ich.po.GraphNodeVO;
import com.chuzhou.ich.po.GraphVO;
import com.chuzhou.ich.service.GraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数字图谱服务实现
 *
 * 节点分类约定：0=非遗项目 1=传承人 2=地域 3=分类
 * 关系由业务外键自动推导，并合并 graph_relation 表中的自定义关系。
 */
@Service
@RequiredArgsConstructor
public class GraphServiceImpl implements GraphService {

    private final HeritageProjectMapper projectMapper;
    private final InheritorMapper inheritorMapper;
    private final RegionMapper regionMapper;
    private final CategoryMapper categoryMapper;
    private final GraphRelationMapper relationMapper;

    @Override
    public GraphVO getGraph() {
        List<HeritageProject> projects = projectMapper.selectList(null);
        List<Inheritor> inheritors = inheritorMapper.selectList(null);
        List<Region> regions = regionMapper.selectList(null);
        List<Category> categories = categoryMapper.selectList(null);

        // 名称映射
        Map<Long, String> projectNames = projects.stream()
                .collect(Collectors.toMap(HeritageProject::getId, HeritageProject::getName));
        Map<Long, String> inheritorNames = inheritors.stream()
                .collect(Collectors.toMap(Inheritor::getId, Inheritor::getName));
        Map<Long, String> regionNames = regions.stream()
                .collect(Collectors.toMap(Region::getId, Region::getName));
        Map<Long, String> categoryNames = categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        // 节点集合（去重），同时统计节点度数
        Map<String, GraphNodeVO> nodeMap = new LinkedHashMap<>();
        Map<String, Integer> degree = new HashMap<>();

        // 分类节点（category=3）
        categories.forEach(c -> addNode(nodeMap, "category_" + c.getId(), c.getName(), 3, degree));
        // 地域节点（category=2）
        regions.forEach(r -> addNode(nodeMap, "region_" + r.getId(), r.getName(), 2, degree));
        // 非遗项目节点（category=0）
        projects.forEach(p -> addNode(nodeMap, "heritage_" + p.getId(), p.getName(), 0, degree));
        // 传承人节点（category=1）
        inheritors.forEach(i -> addNode(nodeMap, "inheritor_" + i.getId(), i.getName(), 1, degree));

        // 边集合
        List<GraphLinkVO> links = new ArrayList<>();

        // 1) 项目 -> 分类（项目属于分类）
        projects.forEach(p -> {
            if (p.getCategoryId() != null) {
                addLink(links, "heritage_" + p.getId(), "category_" + p.getCategoryId(), "分类", nodeMap, degree);
            }
        });

        // 2) 项目 -> 地域（项目位于地域）
        projects.forEach(p -> {
            if (p.getRegionId() != null) {
                addLink(links, "heritage_" + p.getId(), "region_" + p.getRegionId(), "地域", nodeMap, degree);
            }
        });

        // 3) 传承人 -> 项目（传承人传承项目）
        inheritors.forEach(i -> {
            if (i.getHeritageProjectId() != null) {
                addLink(links, "inheritor_" + i.getId(), "heritage_" + i.getHeritageProjectId(), "传承", nodeMap, degree);
            }
        });

        // 4) 传承人 -> 地域（传承人所在区域）
        inheritors.forEach(i -> {
            if (i.getRegionId() != null) {
                addLink(links, "inheritor_" + i.getId(), "region_" + i.getRegionId(), "地域", nodeMap, degree);
            }
        });

        // 5) 自定义关系（graph_relation 表）
        List<GraphRelation> relations = relationMapper.selectList(new LambdaQueryWrapper<GraphRelation>());
        relations.forEach(r -> {
            String source = r.getSourceType() + "_" + r.getSourceId();
            String target = r.getTargetType() + "_" + r.getTargetId();
            String label = r.getRelationName() != null ? r.getRelationName() : "关联";
            // 确保两端节点存在（动态补节点）
            ensureNode(nodeMap, source, r.getSourceType(), r.getSourceId(), degree, projectNames, inheritorNames, regionNames, categoryNames);
            ensureNode(nodeMap, target, r.getTargetType(), r.getTargetId(), degree, projectNames, inheritorNames, regionNames, categoryNames);
            addLink(links, source, target, label, nodeMap, degree);
        });

        // 节点大小 = 基础大小 + 度数
        nodeMap.values().forEach(n -> n.setSymbolSize(30 + degree.getOrDefault(n.getId(), 0) * 6));

        GraphVO vo = new GraphVO();
        vo.setCategories(buildCategories());
        vo.setNodes(new ArrayList<>(nodeMap.values()));
        vo.setLinks(links);
        return vo;
    }

    private void addNode(Map<String, GraphNodeVO> nodeMap, String id, String name, int category, Map<String, Integer> degree) {
        nodeMap.computeIfAbsent(id, k -> {
            GraphNodeVO n = new GraphNodeVO();
            n.setId(k);
            n.setName(name);
            n.setCategory(category);
            return n;
        });
    }

    private void ensureNode(Map<String, GraphNodeVO> nodeMap, String id, String type, Long refId,
                            Map<String, Integer> degree,
                            Map<Long, String> projectNames, Map<Long, String> inheritorNames,
                            Map<Long, String> regionNames, Map<Long, String> categoryNames) {
        if (nodeMap.containsKey(id)) {
            return;
        }
        String name = id;
        int category = 0;
        switch (type) {
            case "heritage" -> { name = projectNames.getOrDefault(refId, id); category = 0; }
            case "inheritor" -> { name = inheritorNames.getOrDefault(refId, id); category = 1; }
            case "region" -> { name = regionNames.getOrDefault(refId, id); category = 2; }
            case "category" -> { name = categoryNames.getOrDefault(refId, id); category = 3; }
        }
        addNode(nodeMap, id, name, category, degree);
    }

    private void addLink(List<GraphLinkVO> links, String source, String target, String label,
                         Map<String, GraphNodeVO> nodeMap, Map<String, Integer> degree) {
        if (source.equals(target)) {
            return;
        }
        GraphLinkVO link = new GraphLinkVO();
        link.setSource(source);
        link.setTarget(target);
        link.setValue(label);
        links.add(link);
        degree.merge(source, 1, Integer::sum);
        degree.merge(target, 1, Integer::sum);
    }

    private List<Map<String, String>> buildCategories() {
        List<Map<String, String>> list = new ArrayList<>();
        list.add(Map.of("name", "非遗项目"));
        list.add(Map.of("name", "传承人"));
        list.add(Map.of("name", "地域"));
        list.add(Map.of("name", "分类"));
        return list;
    }
}
