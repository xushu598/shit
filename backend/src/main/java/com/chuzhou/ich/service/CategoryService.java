package com.chuzhou.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chuzhou.ich.entity.Category;

import java.util.List;

/**
 * 分类服务
 */
public interface CategoryService extends IService<Category> {

    /** 查询分类树 */
    List<Category> tree();
}
