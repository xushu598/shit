package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuzhou.ich.entity.Category;
import com.chuzhou.ich.entity.HeritageProject;
import com.chuzhou.ich.entity.Region;
import com.chuzhou.ich.mapper.CategoryMapper;
import com.chuzhou.ich.mapper.HeritageProjectMapper;
import com.chuzhou.ich.mapper.RegionMapper;
import com.chuzhou.ich.po.HeritageProjectVO;
import com.chuzhou.ich.service.HeritageProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 非遗项目服务实现
 */
@Service
@RequiredArgsConstructor
public class HeritageProjectServiceImpl extends ServiceImpl<HeritageProjectMapper, HeritageProject> implements HeritageProjectService {

    private final CategoryMapper categoryMapper;
    private final RegionMapper regionMapper;

    @Override
    public IPage<HeritageProjectVO> pageVO(long current, long size, String name, Long categoryId, Long regionId) {
        LambdaQueryWrapper<HeritageProject> wrapper = new LambdaQueryWrapper<HeritageProject>()
                .like(StringUtils.hasText(name), HeritageProject::getName, name)
                .eq(categoryId != null, HeritageProject::getCategoryId, categoryId)
                .eq(regionId != null, HeritageProject::getRegionId, regionId)
                .orderByAsc(HeritageProject::getId);

        java.util.List<HeritageProject> all = list(wrapper);
        long total = all.size();
        int from = (int) Math.min((current - 1) * size, total);
        int to = (int) Math.min(from + size, total);
        IPage<HeritageProject> page = new Page<>(current, size, total);
        page.setRecords(all.subList(from, to));

        // 批量查名称
        Map<Long, String> categoryNames = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<Long, String> regionNames = regionMapper.selectList(null).stream()
                .collect(Collectors.toMap(Region::getId, Region::getName));

        IPage<HeritageProjectVO> voPage = new Page<>(current, size, page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(p -> {
            HeritageProjectVO vo = new HeritageProjectVO();
            BeanUtils.copyProperties(p, vo);
            vo.setCategoryName(p.getCategoryId() != null ? categoryNames.get(p.getCategoryId()) : null);
            vo.setRegionName(p.getRegionId() != null ? regionNames.get(p.getRegionId()) : null);
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public HeritageProjectVO detail(Long id) {
        HeritageProject project = list(new LambdaQueryWrapper<HeritageProject>()
                        .eq(HeritageProject::getId, id))
                .stream().findFirst().orElse(null);
        if (project == null) {
            return null;
        }

        HeritageProjectVO vo = new HeritageProjectVO();
        BeanUtils.copyProperties(project, vo);
        if (project.getCategoryId() != null) {
            Category category = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                            .eq(Category::getId, project.getCategoryId()))
                    .stream().findFirst().orElse(null);
            vo.setCategoryName(category != null ? category.getName() : null);
        }
        if (project.getRegionId() != null) {
            Region region = regionMapper.selectList(new LambdaQueryWrapper<Region>()
                            .eq(Region::getId, project.getRegionId()))
                    .stream().findFirst().orElse(null);
            vo.setRegionName(region != null ? region.getName() : null);
        }
        return vo;
    }
}
