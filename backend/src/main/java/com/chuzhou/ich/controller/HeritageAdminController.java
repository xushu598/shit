package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chuzhou.ich.common.PageResult;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.Category;
import com.chuzhou.ich.entity.HeritageProject;
import com.chuzhou.ich.po.HeritageProjectVO;
import com.chuzhou.ich.service.CategoryService;
import com.chuzhou.ich.service.HeritageProjectService;
import com.chuzhou.ich.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 非遗项目管理接口（/api/admin/** 需管理员权限）
 */
@RestController
@RequestMapping("/api/admin/heritage")
@RequiredArgsConstructor
public class HeritageAdminController {

    private final HeritageProjectService projectService;
    private final CategoryService categoryService;
    private final RegionService regionService;

    // ---------- 非遗项目 ----------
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
    public Result<HeritageProject> getProject(@PathVariable Long id) {
        return Result.success(projectService.getOne(
                new LambdaQueryWrapper<HeritageProject>().eq(HeritageProject::getId, id)));
    }

    @PostMapping("/project")
    public Result<Void> saveProject(@RequestBody HeritageProject project) {
        projectService.saveOrUpdate(project);
        return Result.success();
    }

    @DeleteMapping("/project/{id}")
    public Result<Void> deleteProject(@PathVariable Long id) {
        projectService.removeById(id);
        return Result.success();
    }

    // ---------- 分类 ----------
    @GetMapping("/category/tree")
    public Result<List<Category>> categoryTree() {
        return Result.success(categoryService.tree());
    }

    @PostMapping("/category")
    public Result<Void> saveCategory(@RequestBody Category category) {
        categoryService.saveOrUpdate(category);
        return Result.success();
    }

    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success();
    }

    // ---------- 地域 ----------
    @GetMapping("/region/tree")
    public Result<List<com.chuzhou.ich.entity.Region>> regionTree() {
        return Result.success(regionService.tree());
    }

    @PostMapping("/region")
    public Result<Void> saveRegion(@RequestBody com.chuzhou.ich.entity.Region region) {
        regionService.saveOrUpdate(region);
        return Result.success();
    }

    @DeleteMapping("/region/{id}")
    public Result<Void> deleteRegion(@PathVariable Long id) {
        regionService.removeById(id);
        return Result.success();
    }
}
