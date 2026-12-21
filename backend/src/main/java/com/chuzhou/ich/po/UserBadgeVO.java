package com.chuzhou.ich.po;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户徽章展示对象
 */
@Data
public class UserBadgeVO {

    private Long id;

    private String code;

    private String name;

    private String description;

    private String image;

    private String material;

    private String designStyle;

    private String designDesc;

    private String rarity;

    private Integer limited;

    private Integer totalQuantity;

    private Integer issuedQuantity;

    private String serialPrefix;

    private String serialNo;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String routeName;

    private LocalDateTime earnedTime;

    private Boolean earned;
}
