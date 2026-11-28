package com.ruoyi.common.wechat;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信小程序配置，对应 ruoyi.wechat.miniapp。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.wechat.miniapp")
public class WeChatMiniProgramProperties
{
    /** 小程序 AppID */
    private String appid;

    /** 小程序 AppSecret */
    private String secret;

    /** 小程序用户令牌密钥，与后台 token.secret 分开 */
    private String jwtSecret;

    /** 令牌有效期，单位分钟 */
    private long expireTime;

    public String getAppid()
    {
        return appid;
    }

    public void setAppid(String appid)
    {
        this.appid = appid;
    }

    public String getSecret()
    {
        return secret;
    }

    public void setSecret(String secret)
    {
        this.secret = secret;
    }

    public String getJwtSecret()
    {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret)
    {
        this.jwtSecret = jwtSecret;
    }

    public long getExpireTime()
    {
        return expireTime;
    }

    public void setExpireTime(long expireTime)
    {
        this.expireTime = expireTime;
    }
}
