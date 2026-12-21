package com.chuzhou.ich.controller;

import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.po.UserBadgeVO;
import com.chuzhou.ich.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户徽章接口
 */
@RestController
@RequestMapping("/api/badges")
@RequiredArgsConstructor
public class BadgeController {

    private final RouteService routeService;

    @GetMapping("/mine")
    public Result<List<UserBadgeVO>> mine() {
        return Result.success(routeService.myBadges(UserContext.getUserId()));
    }
}
