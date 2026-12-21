package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chuzhou.ich.common.PageResult;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.Inheritor;
import com.chuzhou.ich.po.InheritorVO;
import com.chuzhou.ich.service.InheritorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 传承人管理接口
 */
@RestController
@RequestMapping("/api/admin/inheritor")
@RequiredArgsConstructor
public class InheritorAdminController {

    private final InheritorService inheritorService;

    @GetMapping("/page")
    public Result<PageResult<InheritorVO>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long projectId) {
        IPage<InheritorVO> page = inheritorService.pageVO(current, size, name, projectId);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<Inheritor> get(@PathVariable Long id) {
        return Result.success(inheritorService.getOne(
                new LambdaQueryWrapper<Inheritor>().eq(Inheritor::getId, id)));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Inheritor inheritor) {
        inheritorService.saveOrUpdate(inheritor);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inheritorService.removeById(id);
        return Result.success();
    }
}
