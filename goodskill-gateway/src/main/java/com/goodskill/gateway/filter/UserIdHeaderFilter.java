package com.goodskill.gateway.filter;

import cn.dev33.satoken.stp.StpUtil;
import com.goodskill.core.enums.CommonConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 将 Sa-Token 登录用户 ID 透传到下游服务的 userId 请求头。
 * <p>
 * 原 SaTokenConfiguration 中对 request.mutate() 的调用不会影响继续传递的 exchange，
 * 这里在网关过滤器链中统一补写，供下游 UserInfoUtil 读取。
 */
@Component
@Slf4j
public class UserIdHeaderFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        if (StringUtils.hasText(request.getHeaders().getFirst(CommonConstants.USER_ID_HEADER))) {
            return chain.filter(exchange);
        }
        String token = request.getHeaders().getFirst("access_token");
        if (!StringUtils.hasText(token)) {
            return chain.filter(exchange);
        }
        try {
            Object loginId = StpUtil.getLoginIdByToken(token);
            if (loginId != null) {
                ServerHttpRequest mutated = request.mutate()
                        .header(CommonConstants.USER_ID_HEADER, String.valueOf(loginId))
                        .build();
                return chain.filter(exchange.mutate().request(mutated).build());
            }
        } catch (Exception e) {
            log.debug("透传userId失败: {}", e.getMessage());
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -10;
    }
}
