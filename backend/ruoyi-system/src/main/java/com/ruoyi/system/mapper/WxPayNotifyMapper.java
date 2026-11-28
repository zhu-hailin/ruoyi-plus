package com.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/**
 * 微信支付通知幂等。通知编号重复时插入被忽略。
 *
 * @author ruoyi
 */
public interface WxPayNotifyMapper
{
    @Insert("""
            insert ignore into wx_pay_notify (notify_id, event_type, out_trade_no, create_time)
            values (#{notifyId}, #{eventType}, #{outTradeNo}, sysdate())
            """)
    int insertIgnore(@Param("notifyId") String notifyId, @Param("eventType") String eventType,
            @Param("outTradeNo") String outTradeNo);
}
