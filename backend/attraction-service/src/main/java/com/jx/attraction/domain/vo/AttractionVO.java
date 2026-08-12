package com.jx.attraction.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AttractionVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String city;
    private String district;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String level;
    private String summary;
    private String detail;
    private String coverImage;
    private String images;
    private String openTime;
    private String closeTime;
    private BigDecimal avgPlayHour;
    private BigDecimal score;
    private Integer reviewCount;
    private Integer status;
    /** 最低票价 */
    private BigDecimal minPrice;
    private List<SkuVO> skus;
}
