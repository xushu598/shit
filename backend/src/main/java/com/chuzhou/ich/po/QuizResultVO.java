package com.chuzhou.ich.po;

import lombok.Data;

import java.util.List;

/**
 * 答题结果 VO
 */
@Data
public class QuizResultVO {

    /** 总题数 */
    private Integer total;

    /** 答对题数 */
    private Integer correct;

    /** 得分 */
    private Integer score;

    /** 获得积分 */
    private Integer pointsEarned;

    /** 本次新获得的徽章 */
    private RouteBadgeVO newBadge;

    /** 每题判定（含正确答案与解析） */
    private List<Item> items;

    @Data
    public static class Item {
        private Long questionId;
        private String userAnswer;
        private String correctAnswer;
        private Boolean isCorrect;
        private String analysis;
    }
}
