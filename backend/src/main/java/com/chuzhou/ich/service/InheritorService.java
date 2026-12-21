package com.chuzhou.ich.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chuzhou.ich.entity.Inheritor;
import com.chuzhou.ich.po.InheritorVO;

/**
 * 传承人服务
 */
public interface InheritorService extends IService<Inheritor> {

    /** 分页查询（含项目名、地域名） */
    IPage<InheritorVO> pageVO(long current, long size, String name, Long projectId);
}
