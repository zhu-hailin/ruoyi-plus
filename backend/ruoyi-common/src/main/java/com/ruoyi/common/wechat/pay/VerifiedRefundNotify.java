package com.ruoyi.common.wechat.pay;

/**
 * 验签并解密后的退款通知。
 *
 * @author ruoyi
 */
public class VerifiedRefundNotify
{
    private String notifyId;

    private String eventType;

    private WxRefundSnapshot refund;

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

    public WxRefundSnapshot getRefund()
    {
        return refund;
    }

    public void setRefund(WxRefundSnapshot refund)
    {
        this.refund = refund;
    }
}
