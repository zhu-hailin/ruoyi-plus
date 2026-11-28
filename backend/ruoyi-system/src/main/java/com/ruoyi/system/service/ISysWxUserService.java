package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.WxLoginResult;
import com.ruoyi.system.domain.vo.WxUserProfile;

/**
 * 微信小程序登录
 *
 * @author ruoyi
 */
public interface ISysWxUserService
{
    /**
     * 用 wx.login 的 code 登录。不存在的 openid 会创建用户。
     */
    WxLoginResult login(String code, String ip);

    /**
     * 按令牌中的用户 ID 读取仍启用的用户。
     */
    WxUserProfile getEnabledUser(Long userId);
}
