package com.jx.transport.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeatVO {
    private Long id;
    private Long transportId;
    private String seatType;
    private BigDecimal price;
    private Integer totalStock;
    private Integer remainStock;
    private Integer status;
}
