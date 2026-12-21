package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chuzhou.ich.common.PageResult;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.Question;
import com.chuzhou.ich.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 题库管理接口（管理员）
 */
@RestController
@RequestMapping("/api/admin/quiz")
@RequiredArgsConstructor
public class QuizAdminController {

    private final QuizService quizService;

    @GetMapping("/page")
    public Result<PageResult<Question>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String type) {
        IPage<Question> page = quizService.page(new Page<>(current, size),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Question>()
                        .eq(type != null && !type.isEmpty(), Question::getType, type)
                        .orderByDesc(Question::getId));
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<Question> get(@PathVariable Long id) {
        return Result.success(quizService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Question question) {
        quizService.saveOrUpdate(question);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        quizService.removeById(id);
        return Result.success();
    }
}
