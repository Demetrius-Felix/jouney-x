package com.jx.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.review.domain.po.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /** 目标评价统计 */
    @Select("SELECT ROUND(AVG(rating), 1) AS avgRating, COUNT(*) AS count FROM review " +
            "WHERE target_type = #{targetType} AND target_id = #{targetId} AND status = 1")
    StatsResult selectStats(@Param("targetType") Integer targetType, @Param("targetId") Long targetId);

    class StatsResult {
        public BigDecimal avgRating;
        public Long count;
    }
}
