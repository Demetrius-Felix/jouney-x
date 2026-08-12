package com.jx.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "jx.auth")
public class AuthProperties {
    /** 完全公开的路径前缀（不区分请求方法） */
    private List<String> excludePaths = new ArrayList<>();
    /** 仅公开 GET 读接口的路径前缀（写操作仍需登录） */
    private List<String> browsePaths = new ArrayList<>();
    /** 仅管理员可访问的路径前缀 */
    private List<String> adminPaths = List.of("/api/admin");
}
