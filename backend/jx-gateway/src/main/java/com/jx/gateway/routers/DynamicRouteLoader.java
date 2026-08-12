package com.jx.gateway.routers;

import cn.hutool.json.JSONUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionWriter;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * Nacos 动态路由加载器：从 Nacos 配置中心读取 jx-gateway-routes.json 并动态刷新路由，
 * 实现路由的配置化、热更新
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DynamicRouteLoader implements InitializingBean {

    public static final String DATA_ID = "jx-gateway-routes.json";
    public static final String GROUP = "DEFAULT_GROUP";

    private final RouteDefinitionWriter routeDefinitionWriter;
    private final Environment environment;

    @Override
    public void afterPropertiesSet() {
        String serverAddr = environment.getProperty("spring.cloud.nacos.server-addr", "localhost:8848");
        Properties props = new Properties();
        props.setProperty("serverAddr", serverAddr);
        try {
            ConfigService configService = NacosFactory.createConfigService(props);
            String configInfo = configService.getConfigAndSignListener(DATA_ID, GROUP, 5000, new Listener() {
                @Override
                public Executor getExecutor() {
                    return null;
                }

                @Override
                public void receiveConfigInfo(String configInfo) {
                    updateRoutes(configInfo);
                }
            });
            updateRoutes(configInfo);
        } catch (NacosException e) {
            log.warn("加载 Nacos 动态路由失败（不影响本地静态路由）: {}", e.getMessage());
        }
    }

    private void updateRoutes(String configInfo) {
        if (StrUtil.isBlank(configInfo)) {
            return;
        }
        List<RouteDefinition> definitions = JSONUtil.toList(configInfo, RouteDefinition.class);
        for (RouteDefinition definition : definitions) {
            try {
                routeDefinitionWriter.save(Mono.just(definition)).subscribe();
                log.info("动态路由已加载: {}", definition.getId());
            } catch (Exception e) {
                log.error("保存动态路由失败: {}", definition.getId(), e);
            }
        }
    }
}
