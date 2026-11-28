package com.ruoyi.system.domain.vo;

/**
 * 小程序登录成功后返回的令牌和用户资料。
 *
 * @author ruoyi
 */
public class WxLoginResult
{
    private String token;

    /** 有效期，单位秒 */
    private long expiresIn;

    private WxUserProfile user;

    public String getToken()
    {
        return token;
    }

    public void setToken(String token)
    {
        this.token = token;
    }

    public long getExpiresIn()
    {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn)
    {
        this.expiresIn = expiresIn;
    }

    public WxUserProfile getUser()
    {
        return user;
    }

    public void setUser(WxUserProfile user)
    {
        this.user = user;
    }
}
