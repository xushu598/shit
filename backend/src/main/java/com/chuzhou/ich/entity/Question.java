package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 题目
 */
@Data
@TableName("question")
public class Question {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String content;

    /** 题型 single单选/multiple多选/judge判断 */
    private String type;

    /** 选项(JSON数组字符串) */
    private String options;

    private String answer;

    private String analysis;

    private Long categoryId;

    /** 难度 1易 2中 3难 */
    private Integer difficulty;

    /** 状态 1启用 0停用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
