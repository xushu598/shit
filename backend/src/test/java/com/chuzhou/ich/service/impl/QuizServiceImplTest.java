package com.chuzhou.ich.service.impl;

import com.chuzhou.ich.entity.Question;
import com.chuzhou.ich.entity.User;
import com.chuzhou.ich.mapper.PointsRecordMapper;
import com.chuzhou.ich.mapper.QuestionMapper;
import com.chuzhou.ich.mapper.QuizRecordMapper;
import com.chuzhou.ich.mapper.UserMapper;
import com.chuzhou.ich.po.QuizResultVO;
import com.chuzhou.ich.po.QuizSubmitDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {

    @Mock
    private QuizRecordMapper quizRecordMapper;

    @Mock
    private PointsRecordMapper pointsRecordMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private QuestionMapper questionMapper;

    private QuizServiceImpl quizService;

    @BeforeEach
    void setUp() {
        quizService = new QuizServiceImpl(quizRecordMapper, pointsRecordMapper, userMapper);
        ReflectionTestUtils.setField(quizService, "baseMapper", questionMapper);
    }

    @Test
    void submitScoresCorrectlyAndAwardsPoints() {
        Question q1 = new Question();
        q1.setId(1L);
        q1.setAnswer("A");
        Question q2 = new Question();
        q2.setId(2L);
        q2.setAnswer("AB");

        when(questionMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(q1, q2));
        when(userMapper.update(any(), any())).thenReturn(1);

        QuizSubmitDTO dto = new QuizSubmitDTO();
        QuizSubmitDTO.Item item1 = new QuizSubmitDTO.Item();
        item1.setQuestionId(1L);
        item1.setUserAnswer("A");
        QuizSubmitDTO.Item item2 = new QuizSubmitDTO.Item();
        item2.setQuestionId(2L);
        item2.setUserAnswer("BA");
        dto.setAnswers(List.of(item1, item2));

        QuizResultVO result = quizService.submit(99L, dto);

        assertEquals(2, result.getTotal());
        assertEquals(2, result.getCorrect());
        assertEquals(20, result.getScore());
        assertEquals(4, result.getPointsEarned());
    }
}
