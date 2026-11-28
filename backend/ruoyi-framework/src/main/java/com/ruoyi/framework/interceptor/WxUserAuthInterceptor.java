package com.ruoyi.framework.interceptor;

import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.wechat.WxMiniProgramTokenService;
import com.ruoyi.system.service.ISysWxUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 校验小程序令牌。身份只放在当前请求里，不写入后台 SecurityContext。
 *
 * @author ruoyi
 */
@Component
public class WxUserAuthInterceptor implements HandlerInterceptor
{
    public static final String CURRENT_USER = "wx.currentUser";

    private final WxMiniProgramTokenService tokenService;

    private final ISysWxUserService wxUserService;

    private final ObjectMapper objectMapper;

    public WxUserAuthInterceptor(WxMiniProgramTokenService tokenService, ISysWxUserService wxUserService, ObjectMapper objectMapper)
    {
        this.tokenService = tokenService;
        this.wxUserService = wxUserService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException
    {
        if (isOpen(request))
        {
            return true;
        }
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        String prefix = Constants.TOKEN_PREFIX;
        if (authorization == null || !authorization.regionMatches(true, 0, prefix, 0, prefix.length())
                || authorization.length() == prefix.length())
        {
            return reject(response, HttpStatus.UNAUTHORIZED.value(), "请先登录");
        }
        try
        {
            long userId = tokenService.parseUserId(authorization.substring(prefix.length()).trim());
            request.setAttribute(CURRENT_USER, wxUserService.getEnabledUser(userId));
            return true;
        }
        catch (ServiceException e)
        {
            int status = e.getCode() != null ? e.getCode() : HttpStatus.UNAUTHORIZED.value();
            return reject(response, status, e.getMessage());
        }
    }

    /**
     * 登录和微信支付回调没有小程序令牌。回调在验签通过前不能进入业务处理。
     */
    private boolean isOpen(HttpServletRequest request)
    {
        if (!"POST".equalsIgnoreCase(request.getMethod()))
        {
            return false;
        }
        String path = request.getServletPath();
        return "/wx/login".equals(path) || "/wx/pay/notify".equals(path) || "/wx/pay/refund/notify".equals(path);
    }

    private boolean reject(HttpServletResponse response, int status, String message) throws IOException
    {
        response.setStatus(status);
        if (status == HttpStatus.UNAUTHORIZED.value())
        {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getOutputStream(), AjaxResult.error(status, message));
        return false;
    }
}
