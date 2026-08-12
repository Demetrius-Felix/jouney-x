package com.jx.attraction.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SkuVO {
    private Long id;
    private Long attractionId;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private Integer sold;
    private String description;
    private Integer status;
}
