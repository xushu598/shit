package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.UserFeedback;
import com.chuzhou.ich.mapper.UserFeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 反馈管理接口。
 */
@RestController
@RequestMapping("/api/admin/feedback")
@RequiredArgsConstructor
public class FeedbackAdminController {

    private final UserFeedbackMapper feedbackMapper;

    @GetMapping
    public Result<List<UserFeedback>> list(@RequestParam(required = false) String type) {
        return Result.success(feedbackMapper.selectList(new LambdaQueryWrapper<UserFeedback>()
                .eq(type != null && !type.isBlank(), UserFeedback::getType, type)
                .orderByDesc(UserFeedback::getCreateTime)));
    }
}
