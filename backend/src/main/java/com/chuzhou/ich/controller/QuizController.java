package com.chuzhou.ich.controller;

import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.po.QuestionVO;
import com.chuzhou.ich.po.QuizResultVO;
import com.chuzhou.ich.po.QuizSubmitDTO;
import com.chuzhou.ich.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 知识测试接口（用户端）
 */
@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    /** 随机抽题，可按难度筛选（1易 2中 3难，不传则随机） */
    @GetMapping("/questions")
    public Result<List<QuestionVO>> questions(
            @RequestParam(defaultValue = "10") int count,
            @RequestParam(required = false) Integer difficulty) {
        return Result.success(quizService.randomQuestions(count, difficulty));
    }

    /** 提交答题 */
    @PostMapping("/submit")
    public Result<QuizResultVO> submit(@RequestBody QuizSubmitDTO dto) {
        return Result.success(quizService.submit(UserContext.getUserId(), dto));
    }
}
