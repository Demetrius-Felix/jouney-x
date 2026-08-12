package com.jx.transport.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.transport.domain.po.TransportSeat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface TransportSeatMapper extends BaseMapper<TransportSeat> {

    /** 乐观扣减座位库存 */
    @Update("UPDATE transport_seat SET remain_stock = remain_stock - #{quantity} " +
            "WHERE id = #{id} AND status = 1 AND remain_stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 释放座位库存 */
    @Update("UPDATE transport_seat SET remain_stock = remain_stock + #{quantity} WHERE id = #{id}")
    int releaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 批量查询各班次最低票价 */
    @Select("<script>" +
            "SELECT transport_id AS transportId, MIN(price) AS minPrice FROM transport_seat " +
            "WHERE status = 1 AND transport_id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach> " +
            "GROUP BY transport_id</script>")
    List<Map<String, Object>> selectMinPriceByTransportIds(@Param("ids") Collection<Long> ids);
}
