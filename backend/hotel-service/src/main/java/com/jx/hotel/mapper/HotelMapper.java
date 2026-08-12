package com.jx.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.hotel.domain.po.Hotel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface HotelMapper extends BaseMapper<Hotel> {

    /** 更新评价统计 */
    @Update("UPDATE hotel SET score = #{score}, review_count = #{reviewCount} WHERE id = #{id}")
    int updateStats(@Param("id") Long id, @Param("score") BigDecimal score, @Param("reviewCount") Integer reviewCount);
}
