package com.jx.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.order.domain.po.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderDetailMapper extends BaseMapper<OrderDetail> {
}
