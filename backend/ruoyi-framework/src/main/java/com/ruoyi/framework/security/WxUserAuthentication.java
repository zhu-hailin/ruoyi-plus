package com.ruoyi.framework.security;

import org.springframework.stereotype.Component;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.wechat.WxMiniProgramTokenService;
import com.ruoyi.common.wechat.WxUserContext.CurrentUser;
import com.ruoyi.system.domain.vo.WxUserProfile;
import com.ruoyi.system.service.ISysWxUserService;

/**
 * 为小程序 HTTP 请求和 WebSocket 握手校验同一种用户令牌。
 */
@Component
public class WxUserAuthentication {
    private final WxMiniProgramTokenService tokenService;
    private final ISysWxUserService wxUserService;

    /**
     * 注入令牌校验和微信用户查询。
     *
     * @param tokenService 小程序令牌校验
     * @param wxUserService 微信用户服务
     */
    public WxUserAuthentication(WxMiniProgramTokenService tokenService, ISysWxUserService wxUserService) {
        this.tokenService = tokenService;
        this.wxUserService = wxUserService;
    }

    /**
     * 从 Bearer 请求头验证令牌和用户状态。
     *
     * @param authorization Authorization 请求头
     * @return 当前有效用户的资料
     * @throws ServiceException 令牌缺失、无效或用户不可用
     */
    public CurrentUser authenticate(String authorization) {
        String prefix = Constants.TOKEN_PREFIX;
        if (authorization == null || !authorization.regionMatches(true, 0, prefix, 0, prefix.length())
                || authorization.length() == prefix.length()) {
            throw new ServiceException("请先登录", 401);
        }
        long userId = tokenService.parseUserId(authorization.substring(prefix.length()).trim());
        WxUserProfile user = wxUserService.getEnabledUser(userId);
        return new CurrentUser(user.getUserId(), user.getNickName(), user.getAvatar());
    }
}
