package com.chuzhou.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 酒店订阅
 */
@Data
@TableName("hotel_subscription")
public class HotelSubscription {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long hotelId;

    private Integer status;

    private LocalDateTime subscribeTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;
}
