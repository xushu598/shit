package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuzhou.ich.entity.Region;
import com.chuzhou.ich.mapper.RegionMapper;
import com.chuzhou.ich.service.RegionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 地域服务实现
 */
@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements RegionService {

    @Override
    public List<Region> tree() {
        List<Region> all = list(new LambdaQueryWrapper<Region>().orderByAsc(Region::getSort));
        if (all.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, List<Region>> childrenMap = all.stream()
                .filter(r -> r.getParentId() != null && r.getParentId() != 0)
                .collect(Collectors.groupingBy(Region::getParentId));

        List<Region> roots = all.stream()
                .filter(r -> r.getParentId() == null || r.getParentId() == 0)
                .collect(Collectors.toList());

        for (Region root : roots) {
            attachChildren(root, childrenMap);
        }
        return roots;
    }

    private void attachChildren(Region parent, Map<Long, List<Region>> childrenMap) {
        List<Region> children = childrenMap.get(parent.getId());
        if (children == null) {
            return;
        }
        parent.setChildren(children);
        for (Region child : children) {
            attachChildren(child, childrenMap);
        }
    }

    @Override
    public List<Region> listDistricts() {
        return list(new LambdaQueryWrapper<Region>()
                .eq(Region::getLevel, 2)
                .orderByAsc(Region::getSort));
    }
}
