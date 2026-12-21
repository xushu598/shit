package com.chuzhou.ich.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chuzhou.ich.common.Result;
import com.chuzhou.ich.common.UserContext;
import com.chuzhou.ich.entity.Hotel;
import com.chuzhou.ich.entity.HotelOrder;
import com.chuzhou.ich.entity.HotelRoom;
import com.chuzhou.ich.exception.BusinessException;
import com.chuzhou.ich.mapper.HotelMapper;
import com.chuzhou.ich.mapper.HotelOrderMapper;
import com.chuzhou.ich.mapper.HotelRoomMapper;
import com.chuzhou.ich.po.HotelOrderCreateDTO;
import com.chuzhou.ich.po.HotelOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 酒店订单接口。演示预订流程，不接入真实支付。
 */
@RestController
@RequestMapping("/api/hotel-orders")
@RequiredArgsConstructor
public class HotelBookingController {

    private final HotelMapper hotelMapper;
    private final HotelRoomMapper hotelRoomMapper;
    private final HotelOrderMapper hotelOrderMapper;

    @PostMapping
    public Result<HotelOrderVO> create(@RequestBody HotelOrderCreateDTO dto) {
        Hotel hotel = hotelMapper.selectById(dto.getHotelId());
        if (hotel == null) {
            throw new BusinessException(404, "住宿不存在");
        }
        HotelRoom room = hotelRoomMapper.selectById(dto.getRoomId());
        if (room == null || !room.getHotelId().equals(hotel.getId())) {
            throw new BusinessException(404, "房型不存在");
        }
        LocalDate checkIn = dto.getCheckIn();
        LocalDate checkOut = dto.getCheckOut();
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new BusinessException(400, "请选择正确的入住和离店日期");
        }
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        int roomCount = dto.getRoomCount() == null || dto.getRoomCount() < 1 ? 1 : dto.getRoomCount();
        BigDecimal totalPrice = room.getPrice()
                .multiply(BigDecimal.valueOf(nights))
                .multiply(BigDecimal.valueOf(roomCount));

        HotelOrder order = new HotelOrder();
        order.setOrderNo("CZ" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", System.currentTimeMillis() % 10000));
        order.setUserId(UserContext.getUserId());
        order.setHotelId(hotel.getId());
        order.setRoomId(room.getId());
        order.setCheckIn(checkIn);
        order.setCheckOut(checkOut);
        order.setNights((int) nights);
        order.setRoomCount(roomCount);
        order.setGuestName(dto.getGuestName());
        order.setGuestPhone(dto.getGuestPhone());
        order.setTotalPrice(totalPrice);
        order.setStatus("PENDING");
        order.setRemark(dto.getRemark());
        hotelOrderMapper.insert(order);
        return Result.success("已提交预订意向", toVO(order, hotel.getName(), room.getName()));
    }

    @GetMapping("/mine")
    public Result<List<HotelOrderVO>> mine() {
        Long userId = UserContext.getUserId();
        List<HotelOrder> orders = hotelOrderMapper.selectList(new LambdaQueryWrapper<HotelOrder>()
                .eq(HotelOrder::getUserId, userId)
                .orderByDesc(HotelOrder::getId));
        Map<Long, String> hotelNames = hotelMapper.selectList(null).stream()
                .collect(Collectors.toMap(Hotel::getId, Hotel::getName, (a, b) -> a));
        Map<Long, String> roomNames = hotelRoomMapper.selectList(null).stream()
                .collect(Collectors.toMap(HotelRoom::getId, HotelRoom::getName, (a, b) -> a));
        return Result.success(orders.stream()
                .map(order -> toVO(order, hotelNames.get(order.getHotelId()), roomNames.get(order.getRoomId())))
                .collect(Collectors.toList()));
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        HotelOrder order = hotelOrderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不可取消");
        }
        order.setStatus("CANCELLED");
        hotelOrderMapper.updateById(order);
        return Result.success("已取消", null);
    }

    private HotelOrderVO toVO(HotelOrder order, String hotelName, String roomName) {
        HotelOrderVO vo = new HotelOrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setHotelId(order.getHotelId());
        vo.setHotelName(hotelName);
        vo.setRoomName(roomName);
        vo.setCheckIn(order.getCheckIn());
        vo.setCheckOut(order.getCheckOut());
        vo.setNights(order.getNights());
        vo.setRoomCount(order.getRoomCount());
        vo.setGuestName(order.getGuestName());
        vo.setGuestPhone(order.getGuestPhone());
        vo.setTotalPrice(order.getTotalPrice());
        vo.setStatus(order.getStatus());
        vo.setRemark(order.getRemark());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }
}
