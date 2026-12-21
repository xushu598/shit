package com.chuzhou.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chuzhou.ich.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
