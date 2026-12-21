package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.SourceReference;
import com.chuzhou.ich.mapper.SourceReferenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 资料来源管理接口
 */
@RestController
@RequestMapping("/api/admin/sources")
@RequiredArgsConstructor
public class SourceReferenceAdminController {

    private final SourceReferenceMapper sourceMapper;

    @GetMapping("/list")
    public Result<List<SourceReference>> list(
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) Long bizId) {
        LambdaQueryWrapper<SourceReference> wrapper = new LambdaQueryWrapper<SourceReference>()
                .eq(StringUtils.hasText(bizType), SourceReference::getBizType, bizType)
                .eq(bizId != null, SourceReference::getBizId, bizId)
                .orderByDesc(SourceReference::getId);
        return Result.success(sourceMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    public Result<SourceReference> get(@PathVariable Long id) {
        return Result.success(sourceMapper.selectOne(
                new LambdaQueryWrapper<SourceReference>().eq(SourceReference::getId, id)));
    }

    @PostMapping
    public Result<Void> save(@RequestBody SourceReference source) {
        sourceMapper.insert(source);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SourceReference source) {
        sourceMapper.updateById(source);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sourceMapper.deleteById(id);
        return Result.success();
    }
}
