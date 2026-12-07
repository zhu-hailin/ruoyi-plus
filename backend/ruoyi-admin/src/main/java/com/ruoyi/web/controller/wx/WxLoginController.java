package com.ruoyi.web.controller.wx;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.common.wechat.WxUserContext;
import com.ruoyi.common.wechat.WxUserContext.CurrentUser;
import com.ruoyi.system.domain.vo.WxUserProfile;
import com.ruoyi.system.service.ISysWxUserService;

/**
 * 微信小程序登录。后台 Spring Security 放行，由 WxUserAuthInterceptor 校验小程序令牌。
 *
 * @author ruoyi
 */
@Anonymous
@RestController
public class WxLoginController {
    private final ISysWxUserService wxUserService;

    public WxLoginController(ISysWxUserService wxUserService) {
        this.wxUserService = wxUserService;
    }

    @PostMapping("/wx/login")
    public AjaxResult login(@RequestBody WxLoginBody body) {
        return AjaxResult.success(wxUserService.login(body.getCode(), IpUtils.getIpAddr()));
    }

    /**
     * 返回当前登录用户的资料。
     *
     * @return 小程序用户资料
     */
    @GetMapping("/wx/me")
    public AjaxResult me() {
        CurrentUser user = WxUserContext.getCurrentUser();
        return AjaxResult.success(new WxUserProfile(user.userId(), user.nickName(), user.avatar()));
    }

    public static class WxLoginBody {
        private String code;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }
}
