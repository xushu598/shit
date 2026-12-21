package com.chuzhou.ich.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chuzhou.ich.entity.User;
import com.chuzhou.ich.po.LoginDTO;
import com.chuzhou.ich.po.LoginVO;
import com.chuzhou.ich.po.RegisterDTO;
import com.chuzhou.ich.po.UserVO;

/**
 * 用户服务
 */
public interface UserService extends IService<User> {

    /** 登录 */
    LoginVO login(LoginDTO dto);

    /** 注册 */
    void register(RegisterDTO dto);

    /** 获取当前登录用户信息 */
    UserVO getCurrentUser();

    /** 初始化管理员账号（幂等） */
    void initAdmin();

    /** 分页查询用户（管理端） */
    IPage<User> pageUser(long current, long size, String username, String role);

    /** 修改用户状态（启用/禁用） */
    void updateStatus(Long id, Integer status);

    /** 修改用户角色 */
    void updateRole(Long id, String role);
}
