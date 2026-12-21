package com.chuzhou.ich.po;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class HotelOrderVO {

    private Long id;

    private String orderNo;

    private Long hotelId;

    private String hotelName;

    private String roomName;

    private LocalDate checkIn;

    private LocalDate checkOut;

    private Integer nights;

    private Integer roomCount;

    private String guestName;

    private String guestPhone;

    private BigDecimal totalPrice;

    private String status;

    private String remark;

    private LocalDateTime createTime;
}
