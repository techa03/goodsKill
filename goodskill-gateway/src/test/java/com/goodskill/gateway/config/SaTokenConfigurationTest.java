package com.goodskill.gateway.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.reactor.context.SaReactorSyncHolder;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.util.SaResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.RequestPath;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 网关 Sa-Token 全局异常处理测试：未登录/无效 token 必须返回 HTTP 401。
 */
@ExtendWith(MockitoExtension.class)
class SaTokenConfigurationTest {

    @Mock
    private ServerWebExchange exchange;
    @Mock
    private ServerHttpRequest request;
    @Mock
    private ServerHttpResponse response;

    private SaReactorFilter filter;

    @BeforeEach
    void setUp() {
        SaTokenConfiguration configuration = new SaTokenConfiguration();
        filter = configuration.getSaReactorFilter();
        when(exchange.getRequest()).thenReturn(request);
        when(exchange.getResponse()).thenReturn(response);
        when(request.getPath()).thenReturn(RequestPath.parse("/api/auth/user/list", null));
        SaReactorSyncHolder.setContext(exchange);
    }

    @AfterEach
    void tearDown() {
        SaReactorSyncHolder.clearContext();
    }

    @Test
    void shouldReturn401WhenTokenMissing() {
        NotLoginException exception = new NotLoginException("未能读取到有效 token", "login", NotLoginException.NOT_TOKEN);

        Object result = filter.error.run(exception);

        verify(response).setStatusCode(HttpStatus.UNAUTHORIZED);
        SaResult saResult = assertInstanceOf(SaResult.class, result);
        assertEquals(SaResult.CODE_ERROR, saResult.getCode());
        assertEquals("未能读取到有效 token", saResult.getMsg());
    }

    @Test
    void shouldReturn401WhenTokenInvalid() {
        NotLoginException exception = new NotLoginException("token 无效", "login", NotLoginException.INVALID_TOKEN);

        Object result = filter.error.run(exception);

        verify(response).setStatusCode(HttpStatus.UNAUTHORIZED);
        assertInstanceOf(SaResult.class, result);
    }

    @Test
    void shouldReturn401WhenTokenExpired() {
        NotLoginException exception = new NotLoginException("token 已过期", "login", NotLoginException.TOKEN_TIMEOUT);

        Object result = filter.error.run(exception);

        verify(response).setStatusCode(HttpStatus.UNAUTHORIZED);
        assertInstanceOf(SaResult.class, result);
    }

    @Test
    void shouldNotSet401ForNonAuthException() {
        Object result = filter.error.run(new RuntimeException("无此权限"));

        verify(response, never()).setStatusCode(HttpStatus.UNAUTHORIZED);
        SaResult saResult = assertInstanceOf(SaResult.class, result);
        assertEquals(SaResult.CODE_ERROR, saResult.getCode());
        assertEquals("无此权限", saResult.getMsg());
    }
}
