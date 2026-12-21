package com.chuzhou.ich.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chuzhou.ich.entity.HeritageProject;
import com.chuzhou.ich.po.HeritageProjectVO;

/**
 * 非遗项目服务
 */
public interface HeritageProjectService extends IService<HeritageProject> {

    /** 分页查询（含分类名、地域名） */
    IPage<HeritageProjectVO> pageVO(long current, long size, String name, Long categoryId, Long regionId);

    /** 项目详情（含分类名、地域名） */
    HeritageProjectVO detail(Long id);
}
