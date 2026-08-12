package com.jx.attraction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.attraction.domain.po.AttractionCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<AttractionCategory> {
}
