package com.jx.review.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReviewStatsVO {
    private BigDecimal avgRating;
    private Long count;
}
