package com.jx.attraction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.attraction.domain.po.AttractionSku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface SkuMapper extends BaseMapper<AttractionSku> {

    /** 乐观扣减库存：原子校验库存充足 */
    @Update("UPDATE attraction_sku SET stock = stock - #{quantity}, sold = sold + #{quantity} " +
            "WHERE id = #{id} AND status = 1 AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 释放库存 */
    @Update("UPDATE attraction_sku SET stock = stock + #{quantity}, sold = GREATEST(sold - #{quantity}, 0) WHERE id = #{id}")
    int releaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 批量查询各景点最低票价 */
    @Select("<script>" +
            "SELECT attraction_id AS attractionId, MIN(price) AS minPrice FROM attraction_sku " +
            "WHERE status = 1 AND attraction_id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach> " +
            "GROUP BY attraction_id</script>")
    List<Map<String, Object>> selectMinPriceByAttractionIds(@Param("ids") Collection<Long> ids);
}
