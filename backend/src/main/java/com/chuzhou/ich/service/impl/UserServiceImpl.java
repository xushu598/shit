package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuzhou.ich.common.JwtUtils;
import com.chuzhou.ich.common.PasswordUtils;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.entity.User;
import com.chuzhou.ich.exception.BusinessException;
import com.chuzhou.ich.mapper.UserMapper;
import com.chuzhou.ich.po.LoginDTO;
import com.chuzhou.ich.po.LoginVO;
import com.chuzhou.ich.po.RegisterDTO;
import com.chuzhou.ich.po.UserVO;
import com.chuzhou.ich.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (user == null || !PasswordUtils.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }

        String token = jwtUtils.createToken(user.getId(), user.getUsername(), user.getRole());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        return vo;
    }

    @Override
    public void register(RegisterDTO dto) {
        long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtils.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setPhone(dto.getPhone());
        user.setRole("user");
        user.setPoints(0);
        user.setStatus(1);
        save(user);
    }

    @Override
    public UserVO getCurrentUser() {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getId, UserContext.getUserId()));
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public void initAdmin() {
        long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        if (count > 0) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(PasswordUtils.encode("admin123"));
        admin.setNickname("系统管理员");
        admin.setRole("admin");
        admin.setPoints(0);
        admin.setStatus(1);
        save(admin);
    }

    @Override
    public IPage<User> pageUser(long current, long size, String username, String role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .like(StringUtils.hasText(username), User::getUsername, username)
                .eq(StringUtils.hasText(role), User::getRole, role)
                .orderByDesc(User::getId);
        List<User> all = list(wrapper);
        long total = all.size();
        int from = (int) Math.min((current - 1) * size, total);
        int to = (int) Math.min(from + size, total);
        Page<User> result = new Page<>(current, size, total);
        result.setRecords(all.subList(from, to));
        return result;
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getId, id));
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        // 不允许禁用 admin 主账号
        if ("admin".equals(user.getUsername()) && "admin".equals(user.getRole())) {
            throw new BusinessException(400, "不能禁用系统管理员账号");
        }
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public void updateRole(Long id, String role) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getId, id));
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setRole(role);
        updateById(user);
    }
}
