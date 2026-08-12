package com.jx.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.user.domain.po.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AddressMapper extends BaseMapper<Address> {

    /** 取消该用户所有默认地址 */
    @Update("UPDATE user_address SET is_default = 0 WHERE user_id = #{userId} AND is_default = 1")
    int clearDefault(@Param("userId") Long userId);
}
