package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuzhou.ich.entity.HeritageProject;
import com.chuzhou.ich.entity.Inheritor;
import com.chuzhou.ich.entity.Region;
import com.chuzhou.ich.mapper.HeritageProjectMapper;
import com.chuzhou.ich.mapper.InheritorMapper;
import com.chuzhou.ich.mapper.RegionMapper;
import com.chuzhou.ich.po.InheritorVO;
import com.chuzhou.ich.service.InheritorService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 传承人服务实现
 */
@Service
@RequiredArgsConstructor
public class InheritorServiceImpl extends ServiceImpl<InheritorMapper, Inheritor> implements InheritorService {

    private final HeritageProjectMapper projectMapper;
    private final RegionMapper regionMapper;

    @Override
    public IPage<InheritorVO> pageVO(long current, long size, String name, Long projectId) {
        LambdaQueryWrapper<Inheritor> wrapper = new LambdaQueryWrapper<Inheritor>()
                .like(StringUtils.hasText(name), Inheritor::getName, name)
                .eq(projectId != null, Inheritor::getHeritageProjectId, projectId)
                .orderByAsc(Inheritor::getId);

        java.util.List<Inheritor> all = list(wrapper);
        long total = all.size();
        int from = (int) Math.min((current - 1) * size, total);
        int to = (int) Math.min(from + size, total);
        IPage<Inheritor> page = new Page<>(current, size, total);
        page.setRecords(all.subList(from, to));

        Map<Long, String> projectNames = projectMapper.selectList(null).stream()
                .collect(Collectors.toMap(HeritageProject::getId, HeritageProject::getName));
        Map<Long, String> regionNames = regionMapper.selectList(null).stream()
                .collect(Collectors.toMap(Region::getId, Region::getName));

        IPage<InheritorVO> voPage = new Page<>(current, size, page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(i -> {
            InheritorVO vo = new InheritorVO();
            BeanUtils.copyProperties(i, vo);
            vo.setProjectName(i.getHeritageProjectId() != null ? projectNames.get(i.getHeritageProjectId()) : null);
            vo.setRegionName(i.getRegionId() != null ? regionNames.get(i.getRegionId()) : null);
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }
}
