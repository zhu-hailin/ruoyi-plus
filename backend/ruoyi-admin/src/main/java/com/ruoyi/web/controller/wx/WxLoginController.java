package com.ruoyi.web.controller.wx;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.framework.interceptor.WxUserAuthInterceptor;
import com.ruoyi.system.service.ISysWxUserService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 微信小程序登录。后台 Spring Security 放行，由 WxUserAuthInterceptor 校验小程序令牌。
 *
 * @author ruoyi
 */
@Anonymous
@RestController
public class WxLoginController
{
    private final ISysWxUserService wxUserService;

    public WxLoginController(ISysWxUserService wxUserService)
    {
        this.wxUserService = wxUserService;
    }

    @PostMapping("/wx/login")
    public AjaxResult login(@RequestBody WxLoginBody body)
    {
        return AjaxResult.success(wxUserService.login(body.getCode(), IpUtils.getIpAddr()));
    }

    @GetMapping("/wx/me")
    public AjaxResult me(HttpServletRequest request)
    {
        return AjaxResult.success(request.getAttribute(WxUserAuthInterceptor.CURRENT_USER));
    }

    public static class WxLoginBody
    {
        private String code;

        public String getCode()
        {
            return code;
        }

        public void setCode(String code)
        {
            this.code = code;
        }
    }
}
