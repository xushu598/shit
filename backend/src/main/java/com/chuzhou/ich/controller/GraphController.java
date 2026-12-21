package com.chuzhou.ich.controller;

import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.po.GraphVO;
import com.chuzhou.ich.service.GraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数字图谱接口
 */
@RestController
@RequestMapping("/api/graph")
@RequiredArgsConstructor
public class GraphController {

    private final GraphService graphService;

    @GetMapping
    public Result<GraphVO> getGraph() {
        return Result.success(graphService.getGraph());
    }
}
