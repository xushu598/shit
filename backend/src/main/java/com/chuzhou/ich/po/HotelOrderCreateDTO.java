package com.chuzhou.ich.po;

import lombok.Data;

import java.time.LocalDate;

@Data
public class HotelOrderCreateDTO {

    private Long hotelId;

    private Long roomId;

    private LocalDate checkIn;

    private LocalDate checkOut;

    private Integer roomCount;

    private String guestName;

    private String guestPhone;

    private String remark;
}
