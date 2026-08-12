package com.jx.itinerary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.itinerary.domain.po.Itinerary;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ItineraryMapper extends BaseMapper<Itinerary> {
}
