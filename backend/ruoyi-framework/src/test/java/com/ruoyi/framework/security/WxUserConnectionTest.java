package com.ruoyi.framework.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.DispatcherServletAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.ServletWebServerFactoryAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.boot.autoconfigure.websocket.servlet.WebSocketServletAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistration;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.wechat.WeChatMiniProgramProperties;
import com.ruoyi.common.wechat.WxMiniProgramTokenService;
import com.ruoyi.common.wechat.WxUserContext;
import com.ruoyi.framework.config.ResourcesConfig;
import com.ruoyi.framework.config.SecurityConfig;
import com.ruoyi.framework.config.WxWebSocketConfig;
import com.ruoyi.framework.config.properties.PermitAllUrlProperties;
import com.ruoyi.framework.interceptor.RepeatSubmitInterceptor;
import com.ruoyi.framework.interceptor.WxUserAuthInterceptor;
import com.ruoyi.framework.security.filter.JwtAuthenticationTokenFilter;
import com.ruoyi.framework.security.handle.AuthenticationEntryPointImpl;
import com.ruoyi.framework.security.handle.LogoutSuccessHandlerImpl;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.domain.vo.WxUserProfile;
import com.ruoyi.system.service.ISysWxUserService;

@SpringBootTest(classes = WxUserConnectionTest.TestApp.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
class WxUserConnectionTest {
    @MockitoBean
    private TokenService adminTokens;

    @LocalServerPort
    private int port;

    @Autowired
    private WxMiniProgramTokenService tokens;

    @Autowired
    private WxUserAuthInterceptor interceptor;

    @Autowired
    private WxWebSocketConfig webSocketConfig;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void clearsContextAfterRequestsAndAsyncHandoff() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new ProbeEndpoints()).addInterceptors(interceptor).build();
        mvc.perform(get("/wx/probe").header(HttpHeaders.AUTHORIZATION, bearer(7)))
                .andExpect(status().isOk()).andExpect(content().string("7"));
        assertEquals(401, assertThrows(ServiceException.class, WxUserContext::getCurrentUser).getCode());

        assertThrows(ServletException.class,
                () -> mvc.perform(get("/wx/probe/failure").header(HttpHeaders.AUTHORIZATION, bearer(8))));
        assertThrows(ServiceException.class, WxUserContext::getCurrentUser);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/wx/probe");
        request.addHeader(HttpHeaders.AUTHORIZATION, bearer(8));
        MockHttpServletResponse response = new MockHttpServletResponse();
        interceptor.preHandle(request, response, this);
        assertEquals(8, WxUserContext.getCurrentUser().userId());
        interceptor.afterConcurrentHandlingStarted(request, response, this);
        assertThrows(ServiceException.class, WxUserContext::getCurrentUser);
    }

    @Test
    void upgradesTheSocketWithWxTokenAndKeepsAdminAuthenticationSeparate() throws Exception {
        SysUser user = new SysUser();
        user.setUserName("admin");
        LoginUser admin = new LoginUser(1L, 1L, user, Set.of("test"));
        when(adminTokens.getLoginUser(any(HttpServletRequest.class))).thenAnswer(invocation -> {
            HttpServletRequest request = invocation.getArgument(0);
            return "Bearer admin-test-token".equals(request.getHeader(HttpHeaders.AUTHORIZATION)) ? admin : null;
        });

        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        URI socketUri = URI.create("ws://127.0.0.1:" + port + WxWebSocketConfig.PATH);
        assertRejected(client, socketUri, "Bearer admin-test-token", 401);
        assertRejected(client, socketUri, "Bearer invalid-token", 401);
        assertRejected(client, socketUri, bearer(9), 403);

        CompletableFuture<Integer> closed = new CompletableFuture<>();
        WebSocket socket = client.newWebSocketBuilder().header(HttpHeaders.AUTHORIZATION, bearer(7))
                .buildAsync(socketUri, new WebSocket.Listener() {
                    @Override
                    public CompletableFuture<Void> onClose(WebSocket webSocket, int statusCode, String reason) {
                        closed.complete(statusCode);
                        return CompletableFuture.completedFuture(null);
                    }
                }).get(5, TimeUnit.SECONDS);
        try {
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "done").get(5, TimeUnit.SECONDS);
            assertEquals(1000, closed.get(5, TimeUnit.SECONDS));
        } finally {
            socket.abort();
        }

        assertEquals("7", request(client, "/wx/probe", bearer(7)).body());
        assertEquals(401, request(client, "/wx/probe", "Bearer admin-test-token").statusCode());
        assertEquals("admin", request(client, "/admin/probe", "Bearer admin-test-token").body());
        assertEquals(401, objectMapper.readTree(request(client, "/admin/probe", bearer(7)).body()).get("code").asInt());
    }

    @Test
    void clearsSocketIdentityOnCloseAndOnTransportError() throws Exception {
        WebSocketHandlerRegistry registry = mock(WebSocketHandlerRegistry.class);
        WebSocketHandlerRegistration registration = mock(WebSocketHandlerRegistration.class);
        when(registry.addHandler(any(WebSocketHandler.class), eq(WxWebSocketConfig.PATH))).thenReturn(registration);
        webSocketConfig.registerWebSocketHandlers(registry);
        ArgumentCaptor<WebSocketHandler> capture = ArgumentCaptor.forClass(WebSocketHandler.class);
        verify(registry).addHandler(capture.capture(), eq(WxWebSocketConfig.PATH));
        WebSocketSession session = mock(WebSocketSession.class);
        Map<String, Object> attributes = new HashMap<>();
        when(session.getAttributes()).thenReturn(attributes);
        when(session.isOpen()).thenReturn(true);

        attributes.put("wxUserId", 7L);
        capture.getValue().afterConnectionClosed(session, CloseStatus.NORMAL);
        assertFalse(attributes.containsKey("wxUserId"));

        attributes.put("wxUserId", 7L);
        capture.getValue().handleTransportError(session, new IllegalStateException("test"));
        assertFalse(attributes.containsKey("wxUserId"));
        verify(session).close(CloseStatus.SERVER_ERROR);
    }

    private void assertRejected(HttpClient client, URI endpoint, String authorization, int expectedStatus) {
        ExecutionException failure = assertThrows(ExecutionException.class,
                () -> client.newWebSocketBuilder().header(HttpHeaders.AUTHORIZATION, authorization)
                        .buildAsync(endpoint, new WebSocket.Listener() {}).get(5, TimeUnit.SECONDS));
        WebSocketHandshakeException rejected = (WebSocketHandshakeException) failure.getCause();
        assertEquals(expectedStatus, rejected.getResponse().statusCode());
    }

    private HttpResponse<String> request(HttpClient client, String path, String authorization) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .header(HttpHeaders.AUTHORIZATION, authorization).timeout(Duration.ofSeconds(5)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String bearer(long userId) {
        return "Bearer " + tokens.createToken(userId);
    }

    @RestController
    static class ProbeEndpoints {
        @Anonymous
        @GetMapping("/wx/probe")
        long wxUserId() {
            return WxUserContext.getCurrentUser().userId();
        }

        @Anonymous
        @GetMapping("/wx/probe/failure")
        void wxFailure() {
            throw new IllegalStateException("test");
        }

        @GetMapping("/admin/probe")
        String admin() {
            return "admin";
        }
    }

    @SpringBootConfiguration(proxyBeanMethods = false)
    @EnableWebSecurity
    @ImportAutoConfiguration({ServletWebServerFactoryAutoConfiguration.class, DispatcherServletAutoConfiguration.class,
            WebMvcAutoConfiguration.class, JacksonAutoConfiguration.class, SecurityFilterAutoConfiguration.class,
            WebSocketServletAutoConfiguration.class})
    @Import({ResourcesConfig.class, WxUserAuthentication.class, WxUserAuthInterceptor.class, WxWebSocketConfig.class,
            SecurityConfig.class, PermitAllUrlProperties.class, AuthenticationEntryPointImpl.class,
            LogoutSuccessHandlerImpl.class, JwtAuthenticationTokenFilter.class, ProbeEndpoints.class})
    static class TestApp {
        @Bean
        WxMiniProgramTokenService wxTokens() {
            WeChatMiniProgramProperties properties = new WeChatMiniProgramProperties();
            properties.setJwtSecret("0123456789abcdef0123456789abcdef");
            properties.setExpireTime(10);
            return new WxMiniProgramTokenService(properties);
        }

        @Bean
        ISysWxUserService wxUsers() {
            ISysWxUserService users = mock(ISysWxUserService.class);
            when(users.getEnabledUser(7L)).thenReturn(new WxUserProfile(7L, "甲", null));
            when(users.getEnabledUser(8L)).thenReturn(new WxUserProfile(8L, "乙", null));
            when(users.getEnabledUser(9L)).thenThrow(new ServiceException("微信用户已停用", 403));
            return users;
        }

        @Bean
        RepeatSubmitInterceptor repeatSubmitInterceptor() throws Exception {
            RepeatSubmitInterceptor interceptor = mock(RepeatSubmitInterceptor.class);
            when(interceptor.preHandle(any(), any(), any())).thenReturn(true);
            return interceptor;
        }
    }
}
