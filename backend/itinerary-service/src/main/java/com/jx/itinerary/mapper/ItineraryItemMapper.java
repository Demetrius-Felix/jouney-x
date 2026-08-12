package com.jx.itinerary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.itinerary.domain.po.ItineraryItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ItineraryItemMapper extends BaseMapper<ItineraryItem> {

    /** 查询某天最大排序值 */
    @Select("SELECT MAX(sort) FROM itinerary_item WHERE itinerary_id = #{itineraryId} AND day_no = #{dayNo}")
    Integer selectMaxSort(@Param("itineraryId") Long itineraryId, @Param("dayNo") Integer dayNo);
}
