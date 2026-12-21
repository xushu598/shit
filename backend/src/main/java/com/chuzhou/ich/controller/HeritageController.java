package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chuzhou.ich.common.PageResult;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.Category;
import com.chuzhou.ich.entity.Inheritor;
import com.chuzhou.ich.entity.Region;
import com.chuzhou.ich.entity.SourceReference;
import com.chuzhou.ich.mapper.SourceReferenceMapper;
import com.chuzhou.ich.po.HeritageProjectVO;
import com.chuzhou.ich.po.InheritorVO;
import com.chuzhou.ich.service.CategoryService;
import com.chuzhou.ich.service.HeritageProjectService;
import com.chuzhou.ich.service.InheritorService;
import com.chuzhou.ich.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 非遗数据公共查询接口（小程序端、图谱使用，登录即可访问）
 */
@RestController
@RequestMapping("/api/heritage")
@RequiredArgsConstructor
public class HeritageController {

    private final HeritageProjectService projectService;
    private final InheritorService inheritorService;
    private final CategoryService categoryService;
    private final RegionService regionService;
    private final SourceReferenceMapper sourceReferenceMapper;

    @GetMapping("/project/page")
    public Result<PageResult<HeritageProjectVO>> pageProject(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long regionId) {
        IPage<HeritageProjectVO> page = projectService.pageVO(current, size, name, categoryId, regionId);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/project/{id}")
    public Result<HeritageProjectVO> getProject(@PathVariable Long id) {
        return Result.success(projectService.detail(id));
    }

    @GetMapping("/project/{id}/sources")
    public Result<List<SourceReference>> projectSources(@PathVariable Long id) {
        return Result.success(sourceReferenceMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SourceReference>()
                        .eq(SourceReference::getBizType, "project")
                        .eq(SourceReference::getBizId, id)
                        .orderByAsc(SourceReference::getId)));
    }

    @GetMapping("/inheritor/page")
    public Result<PageResult<InheritorVO>> pageInheritor(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long projectId) {
        IPage<InheritorVO> page = inheritorService.pageVO(current, size, name, projectId);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/category/tree")
    public Result<List<Category>> categoryTree() {
        return Result.success(categoryService.tree());
    }

    @GetMapping("/region/tree")
    public Result<List<Region>> regionTree() {
        return Result.success(regionService.tree());
    }
}
