package com.chuzhou.ich.po;

import lombok.Data;

/**
 * 路线徽章摘要
 */
@Data
public class RouteBadgeVO {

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
}
