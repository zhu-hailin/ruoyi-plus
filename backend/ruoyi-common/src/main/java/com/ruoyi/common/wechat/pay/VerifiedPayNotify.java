package com.ruoyi.common.wechat.pay;

/**
 * 验签并解密后的支付通知。
 *
 * @author ruoyi
 */
public class VerifiedPayNotify
{
    private String notifyId;

    private String eventType;

    private WxPayOrderSnapshot transaction;

    public String getNotifyId()
    {
        return notifyId;
    }

    public void setNotifyId(String notifyId)
    {
        this.notifyId = notifyId;
    }

    public String getEventType()
    {
        return eventType;
    }

    public void setEventType(String eventType)
    {
        this.eventType = eventType;
    }

    public WxPayOrderSnapshot getTransaction()
    {
        return transaction;
    }

    public void setTransaction(WxPayOrderSnapshot transaction)
    {
        this.transaction = transaction;
    }
}
