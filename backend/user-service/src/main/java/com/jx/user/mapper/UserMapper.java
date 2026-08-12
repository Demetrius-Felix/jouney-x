package com.jx.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.user.domain.po.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
