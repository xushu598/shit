package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuzhou.ich.entity.Category;
import com.chuzhou.ich.mapper.CategoryMapper;
import com.chuzhou.ich.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分类服务实现
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> tree() {
        List<Category> all = list(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        if (all.isEmpty()) {
            return new ArrayList<>();
        }

        // 按 parentId 分组
        Map<Long, List<Category>> childrenMap = all.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() != 0)
                .collect(Collectors.groupingBy(Category::getParentId));

        List<Category> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());

        // 递归挂载子节点
        for (Category root : roots) {
            attachChildren(root, childrenMap);
        }
        return roots;
    }

    private void attachChildren(Category parent, Map<Long, List<Category>> childrenMap) {
        List<Category> children = childrenMap.get(parent.getId());
        if (children == null) {
            return;
        }
        parent.setChildren(children);
        for (Category child : children) {
            attachChildren(child, childrenMap);
        }
    }
}
