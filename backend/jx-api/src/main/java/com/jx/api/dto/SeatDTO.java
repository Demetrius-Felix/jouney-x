package com.jx.api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeatDTO {
    private Long id;
    private Long transportId;
    private String seatType;
    private BigDecimal price;
    private Integer totalStock;
    private Integer remainStock;
    private Integer status;
}
