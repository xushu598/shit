package com.chuzhou.ich.po;

import lombok.Data;

import java.util.List;

/**
 * 答题提交
 */
@Data
public class QuizSubmitDTO {

    private List<Item> answers;

    @Data
    public static class Item {
        private Long questionId;
        private String userAnswer;
    }
}
