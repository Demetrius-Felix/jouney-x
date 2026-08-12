package com.jx.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.auth.domain.po.Account;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AccountMapper extends BaseMapper<Account> {
}
