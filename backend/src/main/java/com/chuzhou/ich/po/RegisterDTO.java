package com.chuzhou.ich.po;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 注册表单
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String nickname;

    private String phone;
}
