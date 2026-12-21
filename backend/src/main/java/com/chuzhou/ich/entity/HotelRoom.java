package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("hotel_room")
public class HotelRoom {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hotelId;

    private String name;

    private BigDecimal price;

    private Integer totalRooms;

    private String bedInfo;

    private String area;

    private String breakfast;

    private String coverImage;

    private Integer status;

    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
