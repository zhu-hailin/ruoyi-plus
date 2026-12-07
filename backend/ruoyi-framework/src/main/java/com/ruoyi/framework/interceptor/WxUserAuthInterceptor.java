package com.ruoyi.framework.interceptor;

import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.wechat.WxUserContext;
import com.ruoyi.framework.security.WxUserAuthentication;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 校验小程序令牌。身份只放在当前请求里，不写入后台 SecurityContext。
 *
 * @author ruoyi
 */
@Component
public class WxUserAuthInterceptor implements AsyncHandlerInterceptor {
    private final WxUserAuthentication authentication;
    private final ObjectMapper objectMapper;

    /**
     * 注入鉴权逻辑和响应序列化器。
     *
     * @param authentication 小程序鉴权
     * @param objectMapper JSON 序列化器
     */
    public WxUserAuthInterceptor(WxUserAuthentication authentication, ObjectMapper objectMapper) {
        this.authentication = authentication;
        this.objectMapper = objectMapper;
    }

    /** {@inheritDoc} */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if (isOpen(request)) {
            return true;
        }
        try {
            WxUserContext.setCurrentUser(authentication.authenticate(request.getHeader(HttpHeaders.AUTHORIZATION)));
            return true;
        } catch (ServiceException e) {
            int status = e.getCode() != null ? e.getCode() : HttpStatus.UNAUTHORIZED.value();
            return reject(response, status, e.getMessage());
        }
    }

    /** {@inheritDoc} */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        WxUserContext.clear();
    }

    /** {@inheritDoc} */
    @Override
    public void afterConcurrentHandlingStarted(HttpServletRequest request, HttpServletResponse response, Object handler) {
        WxUserContext.clear();
    }

    /**
     * 登录和微信支付回调没有小程序令牌。回调在验签通过前不能进入业务处理。
     */
    private boolean isOpen(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String path = request.getServletPath();
        return "/wx/login".equals(path) || "/wx/pay/notify".equals(path) || "/wx/pay/refund/notify".equals(path);
    }

    private boolean reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        if (status == HttpStatus.UNAUTHORIZED.value()) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getOutputStream(), AjaxResult.error(status, message));
        return false;
    }
}
