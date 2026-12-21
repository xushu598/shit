package com.chuzhou.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chuzhou.ich.entity.Route;
import com.chuzhou.ich.po.RouteProgressDTO;
import com.chuzhou.ich.po.RouteProgressResultVO;
import com.chuzhou.ich.po.RouteVO;
import com.chuzhou.ich.po.UserBadgeVO;

import java.util.List;

public interface RouteService extends IService<Route> {

    List<RouteVO> listPublished();

    RouteVO detail(Long routeId);

    RouteProgressResultVO getProgress(Long userId, Long routeId);

    RouteProgressResultVO completeTask(Long userId, RouteProgressDTO dto);

    List<UserBadgeVO> myBadges(Long userId);
}
