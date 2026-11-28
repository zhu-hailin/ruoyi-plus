package com.ruoyi.common.wechat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.exception.ServiceException;

class WeChatLoginTest
{
    @Test
    void parseSuccessfulSessionAndHideSessionKey()
    {
        String json = "{\"openid\":\"openid-1\",\"session_key\":\"session-secret\",\"unionid\":\"union-1\"}";
        WeChatSession session = JSON.parseObject(json, WeChatSession.class);
        assertTrue(session.isSuccess());
        assertEquals("openid-1", session.getOpenid());
        assertEquals("union-1", session.getUnionid());
        assertFalse(session.toString().contains("session-secret"));
    }

    @Test
    void invalidCodeIsNotSuccess()
    {
        WeChatSession session = JSON.parseObject("{\"errcode\":40029,\"errmsg\":\"invalid code\"}", WeChatSession.class);
        assertFalse(session.isSuccess());
        assertEquals(40029, session.getErrcode());
    }

    @Test
    void issueAndParseMiniProgramToken()
    {
        WeChatMiniProgramProperties properties = new WeChatMiniProgramProperties();
        properties.setJwtSecret("0123456789abcdef0123456789abcdef");
        properties.setExpireTime(30);
        WxMiniProgramTokenService tokens = new WxMiniProgramTokenService(properties);

        String token = tokens.createToken(8L);
        assertEquals(8L, tokens.parseUserId(token));
        assertEquals(1800L, tokens.getExpiresInSeconds());
    }

    @Test
    void placeholderSecretCannotIssueToken()
    {
        WeChatMiniProgramProperties properties = new WeChatMiniProgramProperties();
        properties.setJwtSecret("your-miniapp-jwt-secret");
        properties.setExpireTime(30);
        WxMiniProgramTokenService tokens = new WxMiniProgramTokenService(properties);
        assertThrows(ServiceException.class, tokens::requireConfigured);
    }

    @Test
    void adminStyleTokenIsRejected()
    {
        WeChatMiniProgramProperties properties = new WeChatMiniProgramProperties();
        properties.setJwtSecret("0123456789abcdef0123456789abcdef");
        properties.setExpireTime(30);
        WxMiniProgramTokenService tokens = new WxMiniProgramTokenService(properties);
        assertThrows(ServiceException.class, () -> tokens.parseUserId("not-a-miniapp-token"));
    }
}
