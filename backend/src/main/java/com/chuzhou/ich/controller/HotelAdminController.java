package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.entity.Hotel;
import com.chuzhou.ich.mapper.HotelMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 酒店推荐管理接口。
 */
@RestController
@RequestMapping("/api/admin/hotels")
@RequiredArgsConstructor
public class HotelAdminController {

    private final HotelMapper hotelMapper;

    @GetMapping
    public Result<List<Hotel>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long routeId) {
        return Result.success(hotelMapper.selectList(new LambdaQueryWrapper<Hotel>()
                .like(name != null && !name.isBlank(), Hotel::getName, name)
                .eq(routeId != null, Hotel::getRouteId, routeId)
                .orderByAsc(Hotel::getSort)
                .orderByAsc(Hotel::getId)));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Hotel hotel) {
        hotelMapper.insert(hotel);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Hotel hotel) {
        hotelMapper.updateById(hotel);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        hotelMapper.deleteById(id);
        return Result.success();
    }
}
