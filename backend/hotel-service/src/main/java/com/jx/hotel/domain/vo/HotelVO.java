package com.jx.hotel.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HotelVO {
    private Long id;
    private String name;
    private String city;
    private String district;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer starLevel;
    private String phone;
    private String coverImage;
    private String images;
    private String description;
    private String facilities;
    private BigDecimal score;
    private Integer reviewCount;
    private Integer status;
    /** 最低房价 */
    private BigDecimal minPrice;
    private List<RoomTypeVO> roomTypes;
}
