package com.jx.search.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DocVO {
    private Integer docType;
    private String docTypeDesc;
    private Long refId;
    private String title;
    private String subTitle;
    private String city;
    private String coverImage;
    private BigDecimal price;
    private BigDecimal score;
    private Integer reviewCount;
    private String tags;
}
