package com.jx.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.auth.domain.po.VerifyCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface VerifyCodeMapper extends BaseMapper<VerifyCode> {

    /** 校验通过后将验证码标记为已使用 */
    @Update("UPDATE auth_verify_code SET used = 1 WHERE id = #{id}")
    int markUsed(@Param("id") Long id);

    @Update("UPDATE auth_verify_code SET used = 1 WHERE target = #{target} AND scene = #{scene} AND used = 0")
    int invalidateOldCodes(@Param("target") String target, @Param("scene") String scene);

    @Update("UPDATE auth_verify_code SET used = 1 WHERE expire_time < #{now} AND used = 0")
    int cleanExpired(@Param("now") LocalDateTime now);
}
