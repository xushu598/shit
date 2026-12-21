package com.chuzhou.ich.po;

import lombok.Data;

/**
 * 题目 VO（返回给用户，不含正确答案）
 */
@Data
public class QuestionVO {

    private Long id;

    private String content;

    /** 题型 single单选/multiple多选/judge判断 */
    private String type;

    /** 选项 JSON 数组字符串 */
    private String options;

    private Integer difficulty;
}
