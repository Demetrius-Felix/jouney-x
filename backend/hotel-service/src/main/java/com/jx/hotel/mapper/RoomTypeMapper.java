package com.jx.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.hotel.domain.po.RoomType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface RoomTypeMapper extends BaseMapper<RoomType> {

    /** 批量查询各酒店最低房价 */
    @Select("<script>" +
            "SELECT hotel_id AS hotelId, MIN(price) AS minPrice FROM hotel_room_type " +
            "WHERE status = 1 AND hotel_id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach> " +
            "GROUP BY hotel_id</script>")
    List<Map<String, Object>> selectMinPriceByHotelIds(@Param("ids") Collection<Long> ids);
}
