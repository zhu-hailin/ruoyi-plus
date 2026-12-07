package com.ruoyi.web.controller.wx;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.wechat.WeChatPhoneNumberService;
import com.ruoyi.framework.interceptor.WxUserAuthInterceptor;
import com.ruoyi.system.domain.SysWxUser;
import com.ruoyi.system.domain.vo.WxUserProfile;
import com.ruoyi.system.mapper.SysWxUserMapper;

/**
 * 小程序手机号快速验证。code 只能使用一次，openid 用来和当前登录用户核对。
 *
 * @author ruoyi
 */
@Anonymous
@RestController
public class WxPhoneController
{
    @Autowired
    private WeChatPhoneNumberService phoneNumberService;

    @Autowired
    private SysWxUserMapper wxUserMapper;

    @PostMapping("/wx/phone")
    public AjaxResult phone(@RequestBody PhoneBody body, HttpServletRequest request)
    {
        WxUserProfile profile = (WxUserProfile) request.getAttribute(WxUserAuthInterceptor.CURRENT_USER);
        SysWxUser user = profile == null ? null : wxUserMapper.selectById(profile.getUserId());
        if (user == null)
        {
            throw new ServiceException("请先登录", 401);
        }
        return AjaxResult.success(phoneNumberService.getPhoneNumber(body.getCode(), user.getOpenid()));
    }

    public static class PhoneBody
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
