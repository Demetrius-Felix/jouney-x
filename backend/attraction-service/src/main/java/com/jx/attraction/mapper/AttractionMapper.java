package com.jx.attraction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.attraction.domain.po.Attraction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface AttractionMapper extends BaseMapper<Attraction> {

    /** 更新评价统计(评分按加权平均重算) */
    @Update("UPDATE attraction SET score = #{score}, review_count = #{reviewCount} WHERE id = #{id}")
    int updateStats(@Param("id") Long id, @Param("score") BigDecimal score, @Param("reviewCount") Integer reviewCount);
}
