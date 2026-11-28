package com.ruoyi.common.wechat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import com.ruoyi.common.exception.ServiceException;

class WeChatAccessTokenCacheTest
{
    @Test
    void cacheKeyIncludesAppid()
    {
        assertEquals("wechat:miniapp:access_token:wx-app", WeChatAccessTokenService.cacheKey("wx-app"));
        assertEquals("wechat:miniapp:access_token:lock:wx-app", WeChatAccessTokenService.lockKey("wx-app"));
    }

    @Test
    void ttlKeepsASafetyMargin()
    {
        assertEquals(6900, WeChatAccessTokenService.ttlSeconds(7200, 300));
        assertEquals(45, WeChatAccessTokenService.ttlSeconds(345, 300));
        assertEquals(15, WeChatAccessTokenService.ttlSeconds(30, 300));
        assertEquals(7199, WeChatAccessTokenService.ttlSeconds(7200, 0));
    }

    @Test
    void invalidExpiryIsRejected()
    {
        assertThrows(ServiceException.class, () -> WeChatAccessTokenService.ttlSeconds(1, 300));
        assertThrows(ServiceException.class, () -> WeChatAccessTokenService.ttlSeconds(0, 300));
    }

    @Test
    void serverFeatureRequiresMiniappCredentialsWhenEnabled()
    {
        WeChatServerProperties properties = new WeChatServerProperties();
        properties.validate("your-miniapp-appid", "your-miniapp-secret");
        properties.setEnabled(true);
        assertThrows(IllegalStateException.class, () -> properties.validate("your-miniapp-appid", "secret"));
        properties.validate("wx-real-appid", "real-secret");
    }
}
