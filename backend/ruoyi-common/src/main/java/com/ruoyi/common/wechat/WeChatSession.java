package com.ruoyi.common.wechat;

import com.alibaba.fastjson2.annotation.JSONField;
import com.ruoyi.common.utils.StringUtils;

/**
 * 微信 jscode2session 的响应。session_key 只留在服务端。
 *
 * @author ruoyi
 */
public class WeChatSession
{
    @JSONField(name = "openid")
    private String openid;

    @JSONField(name = "session_key")
    private String sessionKey;

    @JSONField(name = "unionid")
    private String unionid;

    @JSONField(name = "errcode")
    private Integer errcode;

    @JSONField(name = "errmsg")
    private String errmsg;

    public boolean isSuccess()
    {
        return (errcode == null || errcode == 0) && StringUtils.isNotEmpty(openid);
    }

    public String getOpenid()
    {
        return openid;
    }

    public void setOpenid(String openid)
    {
        this.openid = openid;
    }

    public String getSessionKey()
    {
        return sessionKey;
    }

    public void setSessionKey(String sessionKey)
    {
        this.sessionKey = sessionKey;
    }

    public String getUnionid()
    {
        return unionid;
    }

    public void setUnionid(String unionid)
    {
        this.unionid = unionid;
    }

    public Integer getErrcode()
    {
        return errcode;
    }

    public void setErrcode(Integer errcode)
    {
        this.errcode = errcode;
    }

    public String getErrmsg()
    {
        return errmsg;
    }

    public void setErrmsg(String errmsg)
    {
        this.errmsg = errmsg;
    }

    @Override
    public String toString()
    {
        return "WeChatSession{openid='" + openid + "', unionid='" + unionid + "', errcode=" + errcode + "}";
    }
}
