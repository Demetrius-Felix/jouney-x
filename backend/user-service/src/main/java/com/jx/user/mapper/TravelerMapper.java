package com.jx.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.user.domain.po.Traveler;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TravelerMapper extends BaseMapper<Traveler> {

    /** 取消该用户所有默认旅客 */
    @Update("UPDATE user_traveler SET is_default = 0 WHERE user_id = #{userId} AND is_default = 1")
    int clearDefault(@Param("userId") Long userId);
}
