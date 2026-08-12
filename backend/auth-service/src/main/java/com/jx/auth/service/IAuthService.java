package com.jx.auth.service;

import com.jx.auth.domain.dto.LoginDTO;
import com.jx.auth.domain.dto.RegisterDTO;
import com.jx.auth.domain.dto.SendCodeDTO;
import com.jx.auth.domain.vo.LoginVO;

public interface IAuthService {

    /** 注册(校验验证码 + 创建账号 + 同步用户资料) */
    LoginVO register(RegisterDTO dto);

    /** 登录 */
    LoginVO login(LoginDTO dto);

    /** 刷新令牌 */
    LoginVO refresh(String refreshToken);

    /** 发送验证码，返回验证码(仅模拟模式) */
    String sendCode(SendCodeDTO dto);
}
