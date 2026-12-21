package com.chuzhou.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chuzhou.ich.entity.Region;

import java.util.List;

/**
 * 地域服务
 */
public interface RegionService extends IService<Region> {

    /** 查询地域树 */
    List<Region> tree();

    /** 查询所有区县（level=2） */
    List<Region> listDistricts();
}
