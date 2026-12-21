package com.chuzhou.ich.po;

import com.chuzhou.ich.entity.Hotel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 酒店展示对象，附加当前用户订阅状态。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HotelVO extends Hotel {

    private String regionName;

    private String routeName;

    private Boolean subscribed;
}
