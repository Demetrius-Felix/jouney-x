package com.jx.api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomTypeDTO {
    private Long id;
    private Long hotelId;
    private String name;
    private String bedType;
    private Integer capacity;
    private BigDecimal price;
    private Integer stock;
    private Integer status;
}
