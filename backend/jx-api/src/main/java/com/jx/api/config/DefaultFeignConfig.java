package com.jx.api.config;

import cn.hutool.json.JSONUtil;
import com.jx.common.constants.CommonConstants;
import com.jx.common.domain.Result;
import com.jx.common.exception.BizIllegalException;
import com.jx.common.utils.UserContext;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Feign 全局配置：透传用户信息 + 统一错误解码
 */
@Slf4j
@Configuration
public class DefaultFeignConfig {

    /** 将当前登录用户透传给下游服务 */
    @Bean
    public RequestInterceptor userInfoRequestInterceptor() {
        return template -> {
            Long userId = UserContext.getUserId();
            if (userId != null) {
                template.header(CommonConstants.HEADER_USER_ID, String.valueOf(userId));
                template.header(CommonConstants.HEADER_USERNAME, UserContext.getUsername() == null ? "" : UserContext.getUsername());
                template.header(CommonConstants.HEADER_ROLE, String.valueOf(UserContext.getRole() == null ? CommonConstants.ROLE_USER : UserContext.getRole()));
            }
        };
    }

    /** 统一解码下游服务返回的业务错误 */
    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> {
            String body = null;
            try (InputStream is = response.body().asInputStream()) {
                body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                log.warn("读取下游响应失败: {}", methodKey, e);
            }
            if (body != null && !body.isBlank()) {
                try {
                    Result<?> result = JSONUtil.toBean(body, Result.class);
                    if (result != null && !result.success()) {
                        return new BizIllegalException(result.getCode(), result.getMsg());
                    }
                } catch (Exception ignore) {
                    // 响应体非标准 Result 结构，走兜底逻辑
                }
            }
            return new BizIllegalException(500, "远程服务调用失败: " + methodKey + ", status=" + response.status());
        };
    }
}
