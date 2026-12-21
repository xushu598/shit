package com.chuzhou.ich.po;

import com.chuzhou.ich.entity.HotelRoom;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class HotelDetailVO extends HotelVO {

    private List<HotelRoom> rooms;
}
