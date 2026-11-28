package com.ruoyi.system.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.wechat.WeChatMiniProgramTemplate;
import com.ruoyi.common.wechat.WeChatSession;
import com.ruoyi.common.wechat.WxMiniProgramTokenService;
import com.ruoyi.system.domain.SysWxUser;
import com.ruoyi.system.domain.vo.WxLoginResult;
import com.ruoyi.system.domain.vo.WxUserProfile;
import com.ruoyi.system.mapper.SysWxUserMapper;
import com.ruoyi.system.service.ISysWxUserService;

/**
 * 微信小程序登录
 *
 * @author ruoyi
 */
@Service
public class SysWxUserServiceImpl implements ISysWxUserService
{
    private static final Logger log = LoggerFactory.getLogger(SysWxUserServiceImpl.class);

    private static final int INVALID_CODE = 40029;

    private static final int CODE_USED = 40163;

    private static final int INVALID_APPID = 40013;

    private static final int INVALID_SECRET = 40125;

    private final WeChatMiniProgramTemplate wechat;

    private final WxMiniProgramTokenService tokenService;

    private final SysWxUserMapper wxUserMapper;

    private final TransactionTemplate transaction;

    public SysWxUserServiceImpl(WeChatMiniProgramTemplate wechat, WxMiniProgramTokenService tokenService,
            SysWxUserMapper wxUserMapper, PlatformTransactionManager transactionManager)
    {
        this.wechat = wechat;
        this.tokenService = tokenService;
        this.wxUserMapper = wxUserMapper;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public WxLoginResult login(String code, String ip)
    {
        if (StringUtils.isEmpty(code) || code.length() > 128)
        {
            throw new ServiceException("请提供有效的微信登录凭证");
        }
        // 先确认能签发令牌，再消耗只能使用一次的 code。
        tokenService.requireConfigured();
        WeChatSession session = exchange(code);
        // 微信请求结束后再开事务，避免外部调用占用数据库连接。
        return transaction.execute(status -> saveLogin(session, ip));
    }

    @Override
    public WxUserProfile getEnabledUser(Long userId)
    {
        SysWxUser user = wxUserMapper.selectById(userId);
        if (user == null)
        {
            throw new ServiceException("用户令牌无效，请重新登录", 401);
        }
        requireEnabled(user);
        return toProfile(user);
    }

    private WxLoginResult saveLogin(WeChatSession session, String ip)
    {
        String openid = session.getOpenid();
        String unionid = session.getUnionid();
        if (!validIdentifier(openid) || (StringUtils.isNotEmpty(unionid) && !validIdentifier(unionid)))
        {
            log.warn("微信登录返回的用户标识无效");
            throw new ServiceException("微信登录服务暂不可用，请稍后重试");
        }
        wxUserMapper.insertIfAbsent(openid, "微信用户");
        SysWxUser user = wxUserMapper.selectByOpenid(openid);
        if (user == null)
        {
            throw new ServiceException("微信用户保存失败");
        }
        requireEnabled(user);
        if (StringUtils.isNotEmpty(unionid) && StringUtils.isNotEmpty(user.getUnionid()) && !unionid.equals(user.getUnionid()))
        {
            throw new ServiceException("微信用户身份冲突，请联系管理员");
        }
        user.setUnionid(StringUtils.isEmpty(user.getUnionid()) ? unionid : null);
        user.setLoginIp(ip);
        try
        {
            wxUserMapper.updateLogin(user);
        }
        catch (DuplicateKeyException e)
        {
            throw new ServiceException("微信用户身份冲突，请联系管理员");
        }

        WxLoginResult result = new WxLoginResult();
        result.setToken(tokenService.createToken(user.getUserId()));
        result.setExpiresIn(tokenService.getExpiresInSeconds());
        result.setUser(toProfile(user));
        return result;
    }

    private WeChatSession exchange(String code)
    {
        WeChatSession session = wechat.code2Session(code);
        Integer errcode = session.getErrcode();
        if (Integer.valueOf(INVALID_CODE).equals(errcode) || Integer.valueOf(CODE_USED).equals(errcode))
        {
            throw new ServiceException("微信登录凭证无效或已使用，请重新获取");
        }
        if (Integer.valueOf(INVALID_APPID).equals(errcode) || Integer.valueOf(INVALID_SECRET).equals(errcode))
        {
            throw new ServiceException("微信小程序配置无效，请检查 ruoyi.wechat.miniapp 的 appid 和 secret");
        }
        if (!session.isSuccess())
        {
            throw new ServiceException("微信登录服务暂不可用，请稍后重试");
        }
        return session;
    }

    private static boolean validIdentifier(String value)
    {
        return value != null && value.length() <= 64 && value.chars().allMatch(ch -> ch > 32 && ch < 127);
    }

    private static void requireEnabled(SysWxUser user)
    {
        if (UserConstants.USER_DISABLE.equals(user.getStatus()))
        {
            throw new ServiceException("微信用户已停用", 403);
        }
    }

    private static WxUserProfile toProfile(SysWxUser user)
    {
        return new WxUserProfile(user.getUserId(), user.getNickName(), user.getAvatar());
    }
}
