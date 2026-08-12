package com.jx.api.dto;

import lombok.Data;

/**
 * 评价统计增量（用于同步更新景点/酒店的评分与评价数）
 */
@Data
public class StatsDTO {
    /** 新增评价的评分增量（1-5） */
    private Double scoreDelta;
    /** 新增评价数增量 */
    private Integer reviewCountDelta;
}
