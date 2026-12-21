package com.chuzhou.ich.po;

import lombok.Data;

/**
 * 用户信息
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String nickname;

    private String avatar;

    private String phone;

    private String role;

    private Integer points;
}
