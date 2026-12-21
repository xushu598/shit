package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 传承人
 */
@Data
@TableName("inheritor")
public class Inheritor {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 性别 0未知 1男 2女 */
    private Integer gender;

    private String birthYear;

    /** 级别：国家级/省级/市级/县级 */
    private String level;

    private Long heritageProjectId;

    private Long regionId;

    private String biography;

    private String avatar;

    /** 状态 1正常 0停用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
