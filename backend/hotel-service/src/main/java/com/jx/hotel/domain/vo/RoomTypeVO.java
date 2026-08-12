package com.jx.hotel.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomTypeVO {
    private Long id;
    private Long hotelId;
    private String name;
    private String bedType;
    private Integer area;
    private Integer capacity;
    private BigDecimal price;
    private String breakfast;
    private Integer windows;
    private Integer stock;
    private Integer status;
}
