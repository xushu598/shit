package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chuzhou.ich.common.PageResult;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.User;
import com.chuzhou.ich.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户管理接口（管理员）
 */
@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class UserAdminController {

    private final UserService userService;

    @GetMapping("/page")
    public Result<PageResult<User>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {
        IPage<User> page = userService.pageUser(current, size, username, role);
        // 脱敏：不返回密码
        page.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(PageResult.of(page));
    }

    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Integer status = Integer.valueOf(body.get("status").toString());
        userService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/role")
    public Result<Void> updateRole(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        String role = body.get("role").toString();
        userService.updateRole(id, role);
        return Result.success();
    }
}
