package com.jx.auth.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jx.api.client.UserClient;
import com.jx.api.dto.UserDTO;
import com.jx.auth.config.SmsProperties;
import com.jx.auth.domain.dto.LoginDTO;
import com.jx.auth.domain.dto.RegisterDTO;
import com.jx.auth.domain.dto.SendCodeDTO;
import com.jx.auth.domain.po.Account;
import com.jx.auth.domain.po.VerifyCode;
import com.jx.auth.domain.vo.LoginVO;
import com.jx.auth.mapper.AccountMapper;
import com.jx.auth.mapper.VerifyCodeMapper;
import com.jx.auth.service.IAuthService;
import com.jx.common.constants.CommonConstants;
import com.jx.common.domain.Result;
import com.jx.common.exception.BadRequestException;
import com.jx.common.exception.BizIllegalException;
import com.jx.common.exception.ForbiddenException;
import com.jx.common.exception.UnauthorizedException;
import com.jx.common.utils.JwtTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private static final Set<String> SCENES = Set.of("REGISTER", "LOGIN", "RESET");
    private static final int CODE_EXPIRE_MINUTES = 5;
    private static final int SEND_INTERVAL_SECONDS = 60;

    private final AccountMapper accountMapper;
    private final VerifyCodeMapper verifyCodeMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTool jwtTool;
    private final UserClient userClient;
    private final SmsProperties smsProperties;

    @Override
    @Transactional
    public LoginVO register(RegisterDTO dto) {
        // 1. 校验验证码
        checkVerifyCode(dto.getPhone(), "REGISTER", dto.getCode());
        // 2. 校验唯一性
        Long usernameCount = accountMapper.selectCount(
                Wrappers.<Account>lambdaQuery().eq(Account::getUsername, dto.getUsername()));
        if (usernameCount > 0) {
            throw new BadRequestException("用户名已存在");
        }
        Long phoneCount = accountMapper.selectCount(
                Wrappers.<Account>lambdaQuery().eq(Account::getPhone, dto.getPhone()));
        if (phoneCount > 0) {
            throw new BadRequestException("该手机号已注册");
        }
        // 3. 创建账号
        Account account = new Account();
        account.setUsername(dto.getUsername());
        account.setPhone(dto.getPhone());
        account.setPassword(passwordEncoder.encode(dto.getPassword()));
        account.setRole(CommonConstants.ROLE_USER);
        account.setStatus(1);
        accountMapper.insert(account);
        // 4. 同步创建用户资料(user-service)，失败则回滚账号
        UserDTO userDTO = new UserDTO();
        userDTO.setId(account.getId());
        userDTO.setNickname(StrUtil.blankToDefault(dto.getNickname(), dto.getUsername()));
        userDTO.setLevel(1);
        userDTO.setPoints(0);
        userDTO.setStatus(1);
        try {
            Result<Void> result = userClient.createUserProfile(userDTO);
            if (result == null || !result.success()) {
                throw new BizIllegalException("用户资料创建失败");
            }
        } catch (Exception e) {
            log.error("注册时同步用户资料失败, accountId={}", account.getId(), e);
            accountMapper.deleteById(account.getId());
            throw new BizIllegalException("注册失败，请稍后重试");
        }
        return buildLoginVO(account);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        Account account = accountMapper.selectOne(Wrappers.<Account>lambdaQuery()
                .eq(Account::getUsername, dto.getUsername())
                .or(w -> w.eq(Account::getPhone, dto.getUsername())));
        if (account == null || !passwordEncoder.matches(dto.getPassword(), account.getPassword())) {
            throw new BadRequestException("用户名或密码错误");
        }
        if (account.getStatus() != null && account.getStatus() == 0) {
            throw new ForbiddenException("账号已被禁用，请联系客服");
        }
        return buildLoginVO(account);
    }

    @Override
    public LoginVO refresh(String refreshToken) {
        JwtTool.Payload payload = jwtTool.parseToken(refreshToken);
        if (!payload.refresh()) {
            throw new UnauthorizedException("请使用刷新令牌");
        }
        Account account = accountMapper.selectById(payload.userId());
        if (account == null) {
            throw new UnauthorizedException("账号不存在");
        }
        if (account.getStatus() != null && account.getStatus() == 0) {
            throw new UnauthorizedException("账号已被禁用");
        }
        return buildLoginVO(account);
    }

    @Override
    public String sendCode(SendCodeDTO dto) {
        if (!SCENES.contains(dto.getScene())) {
            throw new BadRequestException("非法的验证码场景");
        }
        // 防刷：发送间隔限制
        Long recent = verifyCodeMapper.selectCount(Wrappers.<VerifyCode>lambdaQuery()
                .eq(VerifyCode::getTarget, dto.getTarget())
                .eq(VerifyCode::getScene, dto.getScene())
                .gt(VerifyCode::getCreateTime, LocalDateTime.now().minusSeconds(SEND_INTERVAL_SECONDS)));
        if (recent > 0) {
            throw new BizIllegalException("验证码发送过于频繁，请稍后再试");
        }
        // 作废旧码
        verifyCodeMapper.invalidateOldCodes(dto.getTarget(), dto.getScene());
        // 生成并落库
        String code = RandomUtil.randomNumbers(6);
        VerifyCode verifyCode = new VerifyCode();
        verifyCode.setScene(dto.getScene());
        verifyCode.setTarget(dto.getTarget());
        verifyCode.setChannel(StrUtil.blankToDefault(dto.getChannel(), "SMS"));
        verifyCode.setCode(code);
        verifyCode.setExpireTime(LocalDateTime.now().plusMinutes(CODE_EXPIRE_MINUTES));
        verifyCode.setUsed(0);
        verifyCodeMapper.insert(verifyCode);
        // 发送(生产接入短信/邮件服务商)
        if (smsProperties.isMockEnabled()) {
            log.info("[模拟短信] 验证码已发送至 {} : {}", dto.getTarget(), code);
            return code;
        }
        log.info("验证码已发送至 {} (场景:{})", dto.getTarget(), dto.getScene());
        return null;
    }

    private void checkVerifyCode(String target, String scene, String code) {
        VerifyCode verifyCode = verifyCodeMapper.selectOne(Wrappers.<VerifyCode>lambdaQuery()
                .eq(VerifyCode::getTarget, target)
                .eq(VerifyCode::getScene, scene)
                .eq(VerifyCode::getUsed, 0)
                .orderByDesc(VerifyCode::getId)
                .last("LIMIT 1"));
        if (verifyCode == null || !verifyCode.getCode().equals(code)) {
            throw new BadRequestException("验证码错误");
        }
        if (verifyCode.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("验证码已过期，请重新获取");
        }
        verifyCodeMapper.markUsed(verifyCode.getId());
    }

    private LoginVO buildLoginVO(Account account) {
        String accessToken = jwtTool.createAccessToken(account.getId(), account.getUsername(), account.getRole());
        String refreshToken = jwtTool.createRefreshToken(account.getId(), account.getUsername(), account.getRole());
        LoginVO vo = new LoginVO();
        vo.setUserId(account.getId());
        vo.setUsername(account.getUsername());
        vo.setRole(account.getRole());
        vo.setAccessToken(accessToken);
        vo.setRefreshToken(refreshToken);
        return vo;
    }
}
