package com.chuzhou.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chuzhou.ich.entity.Question;
import com.chuzhou.ich.po.QuestionVO;
import com.chuzhou.ich.po.QuizResultVO;
import com.chuzhou.ich.po.QuizSubmitDTO;

import java.util.List;

/**
 * 知识测试服务
 */
public interface QuizService extends IService<Question> {

    /** 随机抽取题目（不含答案），可按难度筛选 */
    List<QuestionVO> randomQuestions(int count, Integer difficulty);

    /** 提交答案并判分 */
    QuizResultVO submit(Long userId, QuizSubmitDTO dto);
}
