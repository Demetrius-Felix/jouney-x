package com.jx.api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SkuDTO {
    private Long id;
    private Long attractionId;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private Integer sold;
    private Integer status;
}
