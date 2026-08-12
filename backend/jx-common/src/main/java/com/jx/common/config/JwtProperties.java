package com.jx.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "jx.jwt")
public class JwtProperties {
    /** HMAC 密钥，长度必须不小于 32 字节 */
    private String secret = "jx-platform-jwt-secret-key-please-change-in-production";
    /** 访问令牌有效期 */
    private Duration tokenTtl = Duration.ofMinutes(30);
    /** 刷新令牌有效期 */
    private Duration refreshTtl = Duration.ofDays(7);
}
