package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.entity.UserFeedback;
import com.chuzhou.ich.mapper.UserFeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户反馈与SUS评测接口。
 */
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final UserFeedbackMapper feedbackMapper;

    @PostMapping
    public Result<Void> submit(@RequestBody UserFeedback feedback) {
        Long userId = UserContext.getUserId();
        feedback.setId(null);
        feedback.setUserId(userId);
        if (feedback.getType() == null || feedback.getType().isBlank()) {
            feedback.setType("SUS");
        }
        feedback.setDeleted(0);
        feedbackMapper.insert(feedback);
        return Result.success("反馈已提交", null);
    }
}
