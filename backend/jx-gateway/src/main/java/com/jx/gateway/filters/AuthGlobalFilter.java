package com.jx.gateway.filters;

import cn.hutool.json.JSONUtil;
import com.jx.common.constants.CommonConstants;
import com.jx.common.domain.Result;
import com.jx.common.exception.UnauthorizedException;
import com.jx.common.utils.JwtTool;
import com.jx.gateway.config.AuthProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * 全局鉴权过滤器：JWT 校验 + 管理员路径校验 + 用户信息透传
 */
@Slf4j
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(AuthProperties.class)
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtTool jwtTool;
    private final AuthProperties authProperties;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 完全公开路径直接放行
        if (isExcluded(path)) {
            return chain.filter(exchange);
        }
        // 浏览类路径仅公开 GET 读接口，写操作仍需登录
        if (isBrowse(path) && HttpMethod.GET.equals(request.getMethod())) {
            return chain.filter(exchange);
        }

        // 校验令牌
        String token = resolveToken(request);
        if (token == null) {
            return unauthorized(exchange, HttpStatus.UNAUTHORIZED, "未登录或令牌缺失");
        }
        JwtTool.Payload payload;
        try {
            payload = jwtTool.parseToken(token);
        } catch (UnauthorizedException e) {
            return unauthorized(exchange, HttpStatus.UNAUTHORIZED, e.getMessage());
        }

        // 管理员路径校验
        if (isAdminPath(path) && !Objects.equals(payload.role(), CommonConstants.ROLE_ADMIN)) {
            return unauthorized(exchange, HttpStatus.FORBIDDEN, "无权限访问");
        }

        // 透传用户信息到下游服务
        ServerHttpRequest newRequest = request.mutate()
                .header(CommonConstants.HEADER_USER_ID, String.valueOf(payload.userId()))
                .header(CommonConstants.HEADER_USERNAME, payload.username() == null ? "" : payload.username())
                .header(CommonConstants.HEADER_ROLE, String.valueOf(payload.role()))
                .build();
        return chain.filter(exchange.mutate().request(newRequest).build());
    }

    private boolean isExcluded(String path) {
        return authProperties.getExcludePaths().stream().anyMatch(path::startsWith);
    }

    private boolean isBrowse(String path) {
        return authProperties.getBrowsePaths().stream().anyMatch(path::startsWith);
    }

    private boolean isAdminPath(String path) {
        return authProperties.getAdminPaths().stream().anyMatch(path::startsWith);
    }

    private String resolveToken(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, HttpStatus status, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = JSONUtil.toJsonStr(Result.error(status.value(), msg));
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
