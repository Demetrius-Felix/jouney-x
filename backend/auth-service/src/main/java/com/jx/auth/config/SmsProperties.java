package com.jx.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jx.sms")
public class SmsProperties {
    /** 模拟短信开关：true 时验证码直接打印日志并在接口返回，便于联调 */
    private boolean mockEnabled = true;
}
