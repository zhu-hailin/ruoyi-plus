package com.ruoyi.common.wechat;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 用稳定版接口获取小程序 access_token，并按提前量写入 Redis。
 *
 * @author ruoyi
 */
@Component
public class WeChatAccessTokenService
{
    private static final Logger log = LoggerFactory.getLogger(WeChatAccessTokenService.class);

    private static final String TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/stable_token";

    @Autowired
    private WeChatServerProperties serverProperties;

    @Autowired
    private WeChatMiniProgramProperties miniappProperties;

    @Autowired
    private WeChatApiClient apiClient;

    @Autowired
    private RedisCache redisCache;

    public static String cacheKey(String appid)
    {
        return CacheConstants.WECHAT_ACCESS_TOKEN_KEY + appid;
    }

    public static String lockKey(String appid)
    {
        return CacheConstants.WECHAT_ACCESS_TOKEN_LOCK_KEY + appid;
    }

    /**
     * 缓存时间比微信返回的 expires_in 短一个提前量，避免用到临界过期的令牌。
     */
    public static int ttlSeconds(int expiresIn, int marginSeconds)
    {
        if (expiresIn <= 1)
        {
            throw new ServiceException("微信返回的 access_token 有效期无效");
        }
        int margin = Math.max(marginSeconds, 0);
        int ttl = expiresIn - margin;
        if (ttl < 1)
        {
            ttl = Math.max(1, expiresIn / 2);
        }
        if (ttl >= expiresIn)
        {
            ttl = expiresIn - 1;
        }
        return ttl;
    }

    public String getAccessToken()
    {
        requireEnabled();
        String appid = miniappProperties.getAppid().trim();
        String key = cacheKey(appid);
        String cached = redisCache.getCacheObject(key);
        if (StringUtils.isNotEmpty(cached))
        {
            return cached;
        }
        boolean locked = redisCache.setCacheObjectIfAbsent(lockKey(appid), "1", 10L, TimeUnit.SECONDS);
        try
        {
            if (!locked)
            {
                cached = redisCache.getCacheObject(key);
                if (StringUtils.isNotEmpty(cached))
                {
                    return cached;
                }
            }
            return refresh(key);
        }
        finally
        {
            if (locked)
            {
                redisCache.deleteObject(lockKey(appid));
            }
        }
    }

    private String refresh(String key)
    {
        Map<String, Object> request = new HashMap<String, Object>();
        request.put("grant_type", "client_credential");
        request.put("appid", miniappProperties.getAppid().trim());
        request.put("secret", miniappProperties.getSecret().trim());
        request.put("force_refresh", Boolean.FALSE);
        String body = apiClient.postJson("stable_token", TOKEN_URL, request);
        JSONObject json = JSON.parseObject(body);
        if (json == null)
        {
            throw new ServiceException("微信 access_token 响应为空");
        }
        Integer errcode = json.getInteger("errcode");
        if (errcode != null && errcode.intValue() != 0)
        {
            log.warn("获取微信 access_token 失败，errcode: {}", errcode);
            throw new ServiceException("获取微信 access_token 失败");
        }
        String token = json.getString("access_token");
        Integer expiresIn = json.getInteger("expires_in");
        if (StringUtils.isEmpty(token) || expiresIn == null)
        {
            throw new ServiceException("微信 access_token 响应不完整");
        }
        int ttl = ttlSeconds(expiresIn.intValue(), serverProperties.getTokenRefreshMarginSeconds());
        redisCache.setCacheObject(key, token, ttl, TimeUnit.SECONDS);
        return token;
    }

    private void requireEnabled()
    {
        if (!serverProperties.isEnabled())
        {
            throw new ServiceException("微信服务端能力未启用");
        }
        serverProperties.validate(miniappProperties.getAppid(), miniappProperties.getSecret());
    }
}
