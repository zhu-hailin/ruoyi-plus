package com.ruoyi.common.wechat.pay;

import java.time.Duration;

/**
 * 记录已见过的回调随机串。返回 false 表示这个随机串已经用过。
 *
 * @author ruoyi
 */
public interface NotifyReplayStore
{
    boolean rememberNonce(String serialNumber, String nonce, Duration ttl);
}
