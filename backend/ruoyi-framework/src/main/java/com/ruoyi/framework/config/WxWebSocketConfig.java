package com.ruoyi.framework.config;

import java.io.IOException;
import java.util.Map;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.security.WxUserAuthentication;

/**
 * 注册微信小程序 WebSocket 握手与连接生命周期。
 */
@Configuration
@EnableWebSocket
public class WxWebSocketConfig implements WebSocketConfigurer {
    public static final String PATH = "/user/ws";

    private static final String USER_ID = "wxUserId";

    private final WxUserAuthentication authentication;

    /**
     * 注入小程序鉴权逻辑。
     *
     * @param authentication 小程序令牌校验
     */
    public WxWebSocketConfig(WxUserAuthentication authentication) {
        this.authentication = authentication;
    }

    /**
     * 注册原生 WebSocket 连接。
     *
     * @param registry Spring WebSocket 注册器
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new WxConnectionHandler(), PATH).addInterceptors(new WxHandshake());
    }

    /**
     * 在协议升级前验证用户，将用户 ID 交给当前连接。
     */
    private final class WxHandshake implements HandshakeInterceptor {
        /** {@inheritDoc} */
        @Override
        public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                WebSocketHandler handler, Map<String, Object> attributes) {
            try {
                long userId = authentication.authenticate(request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION)).userId();
                attributes.put(USER_ID, userId);
                return true;
            } catch (ServiceException e) {
                int status = e.getCode() == null ? HttpStatus.UNAUTHORIZED.value() : e.getCode();
                response.setStatusCode(HttpStatusCode.valueOf(status));
                if (status == HttpStatus.UNAUTHORIZED.value()) {
                    response.getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
                }
                return false;
            }
        }

        /** {@inheritDoc} */
        @Override
        public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                WebSocketHandler handler, Exception exception) {
        }
    }

    /**
     * 管理连接自己的身份属性。
     */
    private static class WxConnectionHandler extends TextWebSocketHandler {
        /** {@inheritDoc} */
        @Override
        public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
            session.getAttributes().remove(USER_ID);
        }

        /** {@inheritDoc} */
        @Override
        public void handleTransportError(WebSocketSession session, Throwable exception) throws IOException {
            session.getAttributes().remove(USER_ID);
            if (session.isOpen()) {
                session.close(CloseStatus.SERVER_ERROR);
            }
        }
    }
}
