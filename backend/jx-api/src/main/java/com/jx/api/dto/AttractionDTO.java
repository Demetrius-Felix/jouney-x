package com.jx.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class AttractionDTO {
    private Long id;
    private Long categoryId;
    private String name;
    private String city;
    private String district;
    private String address;
    private String level;
    private String summary;
    private String coverImage;
    private String openTime;
    private String closeTime;
    private Double avgPlayHour;
    private Double score;
    private Integer reviewCount;
    private Integer status;
    /** 在售门票 SKU 列表 */
    private List<SkuDTO> skus;
}
