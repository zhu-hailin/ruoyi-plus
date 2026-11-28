package com.ruoyi.system.domain.vo;

/**
 * 返回给小程序的用户资料，不包含 openid 和 session_key。
 *
 * @author ruoyi
 */
public class WxUserProfile
{
    private Long userId;

    private String nickName;

    private String avatar;

    public WxUserProfile()
    {
    }

    public WxUserProfile(Long userId, String nickName, String avatar)
    {
        this.userId = userId;
        this.nickName = nickName;
        this.avatar = avatar;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getAvatar()
    {
        return avatar;
    }

    public void setAvatar(String avatar)
    {
        this.avatar = avatar;
    }
}
