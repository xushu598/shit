package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.entity.Hotel;
import com.chuzhou.ich.entity.HotelRoom;
import com.chuzhou.ich.entity.HotelSubscription;
import com.chuzhou.ich.entity.Region;
import com.chuzhou.ich.entity.Route;
import com.chuzhou.ich.exception.BusinessException;
import com.chuzhou.ich.mapper.HotelMapper;
import com.chuzhou.ich.mapper.HotelRoomMapper;
import com.chuzhou.ich.mapper.HotelSubscriptionMapper;
import com.chuzhou.ich.mapper.RegionMapper;
import com.chuzhou.ich.mapper.RouteMapper;
import com.chuzhou.ich.po.HotelDetailVO;
import com.chuzhou.ich.po.HotelVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 酒店推荐与订阅接口。
 */
@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelMapper hotelMapper;
    private final HotelRoomMapper hotelRoomMapper;
    private final HotelSubscriptionMapper subscriptionMapper;
    private final RegionMapper regionMapper;
    private final RouteMapper routeMapper;

    @GetMapping
    public Result<List<HotelVO>> list() {
        List<Hotel> hotels = hotelMapper.selectList(new LambdaQueryWrapper<Hotel>()
                .eq(Hotel::getStatus, 1)
                .orderByAsc(Hotel::getSort)
                .orderByAsc(Hotel::getId));

        return Result.success(toHotelVos(hotels));
    }

    @GetMapping("/search")
    public Result<List<HotelVO>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long routeId,
            @RequestParam(required = false) Long regionId) {
        List<Hotel> hotels = hotelMapper.selectList(new LambdaQueryWrapper<Hotel>()
                .eq(Hotel::getStatus, 1)
                .like(keyword != null && !keyword.isBlank(), Hotel::getName, keyword)
                .eq(routeId != null, Hotel::getRouteId, routeId)
                .eq(regionId != null, Hotel::getRegionId, regionId)
                .orderByAsc(Hotel::getSort)
                .orderByAsc(Hotel::getId));
        return Result.success(toHotelVos(hotels));
    }

    @GetMapping("/{id}")
    public Result<HotelDetailVO> detail(@PathVariable Long id) {
        Hotel hotel = hotelMapper.selectById(id);
        if (hotel == null) {
            throw new BusinessException(404, "酒店不存在");
        }
        HotelDetailVO vo = new HotelDetailVO();
        BeanUtils.copyProperties(hotel, vo);
        List<HotelRoom> rooms = hotelRoomMapper.selectList(new LambdaQueryWrapper<HotelRoom>()
                .eq(HotelRoom::getHotelId, id)
                .eq(HotelRoom::getStatus, 1)
                .orderByAsc(HotelRoom::getSort));
        vo.setRooms(rooms);
        Long userId = UserContext.getUserId();
        if (userId != null) {
            long count = subscriptionMapper.selectCount(new LambdaQueryWrapper<HotelSubscription>()
                    .eq(HotelSubscription::getUserId, userId)
                    .eq(HotelSubscription::getHotelId, id)
                    .eq(HotelSubscription::getStatus, 1));
            vo.setSubscribed(count > 0);
        }
        return Result.success(vo);
    }

    @GetMapping("/{id}/detail")
    public Result<HotelDetailVO> bookingDetail(@PathVariable Long id) {
        Hotel hotel = hotelMapper.selectById(id);
        if (hotel == null) {
            throw new BusinessException(404, "住宿不存在");
        }
        HotelDetailVO vo = new HotelDetailVO();
        BeanUtils.copyProperties(hotel, vo);
        List<HotelRoom> rooms = hotelRoomMapper.selectList(new LambdaQueryWrapper<HotelRoom>()
                .eq(HotelRoom::getHotelId, id)
                .eq(HotelRoom::getStatus, 1)
                .orderByAsc(HotelRoom::getSort));
        vo.setRooms(rooms);
        return Result.success(vo);
    }

    private List<HotelVO> toHotelVos(List<Hotel> hotels) {
        Long userId = UserContext.getUserId();
        Set<Long> subscribedIds = userId == null ? Collections.emptySet()
                : subscriptionMapper.selectList(new LambdaQueryWrapper<HotelSubscription>()
                        .eq(HotelSubscription::getUserId, userId)
                        .eq(HotelSubscription::getStatus, 1))
                .stream().map(HotelSubscription::getHotelId).collect(Collectors.toSet());

        Map<Long, String> regionNames = regionMapper.selectList(null).stream()
                .collect(Collectors.toMap(Region::getId, Region::getName, (a, b) -> a));
        Map<Long, String> routeNames = routeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Route::getId, Route::getName, (a, b) -> a));

        return hotels.stream().map(hotel -> {
            HotelVO vo = new HotelVO();
            BeanUtils.copyProperties(hotel, vo);
            vo.setRegionName(hotel.getRegionId() != null ? regionNames.get(hotel.getRegionId()) : null);
            vo.setRouteName(hotel.getRouteId() != null ? routeNames.get(hotel.getRouteId()) : null);
            vo.setSubscribed(subscribedIds.contains(hotel.getId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @PostMapping("/{id}/subscribe")
    public Result<Void> subscribe(@PathVariable Long id) {
        Hotel hotel = hotelMapper.selectById(id);
        if (hotel == null) {
            throw new BusinessException(404, "酒店不存在");
        }
        Long userId = UserContext.getUserId();
        HotelSubscription existing = subscriptionMapper.selectList(new LambdaQueryWrapper<HotelSubscription>()
                        .eq(HotelSubscription::getUserId, userId)
                        .eq(HotelSubscription::getHotelId, id))
                .stream().findFirst().orElse(null);
        if (existing == null) {
            HotelSubscription subscription = new HotelSubscription();
            subscription.setUserId(userId);
            subscription.setHotelId(id);
            subscription.setStatus(1);
            subscription.setSubscribeTime(LocalDateTime.now());
            subscriptionMapper.insert(subscription);
        } else {
            existing.setStatus(1);
            existing.setSubscribeTime(LocalDateTime.now());
            subscriptionMapper.updateById(existing);
        }
        return Result.success("订阅成功", null);
    }

    @DeleteMapping("/{id}/subscribe")
    public Result<Void> unsubscribe(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        HotelSubscription existing = subscriptionMapper.selectList(new LambdaQueryWrapper<HotelSubscription>()
                        .eq(HotelSubscription::getUserId, userId)
                        .eq(HotelSubscription::getHotelId, id))
                .stream().findFirst().orElse(null);
        if (existing != null) {
            existing.setStatus(0);
            subscriptionMapper.updateById(existing);
        }
        return Result.success("已取消订阅", null);
    }
}
