package com.ruoyi.common.wechat.pay;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.redis.RedisCache;

/**
 * 用 Redis 记住回调随机串。签名时间窗之外的旧报文由时间戳检查拒绝。
 *
 * @author ruoyi
 */
@Component
public class RedisNotifyReplayStore implements NotifyReplayStore
{
    @Autowired
    private RedisCache redisCache;

    @Override
    public boolean rememberNonce(String serialNumber, String nonce, Duration ttl)
    {
        String key = CacheConstants.WECHAT_PAY_NONCE_KEY + serialNumber + ":" + nonce;
        return redisCache.setCacheObjectIfAbsent(key, "1", ttl.getSeconds(), TimeUnit.SECONDS);
    }
}
