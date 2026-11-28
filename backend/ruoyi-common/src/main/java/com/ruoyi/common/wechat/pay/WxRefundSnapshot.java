package com.ruoyi.common.wechat.pay;

/**
 * 微信退款受理或查单结果。
 *
 * @author ruoyi
 */
public class WxRefundSnapshot
{
    private String outRefundNo;

    private String outTradeNo;

    private String refundId;

    private String status;

    private Long refundAmount;

    private Long totalAmount;

    private String successTime;

    public String getOutRefundNo()
    {
        return outRefundNo;
    }

    public void setOutRefundNo(String outRefundNo)
    {
        this.outRefundNo = outRefundNo;
    }

    public String getOutTradeNo()
    {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo)
    {
        this.outTradeNo = outTradeNo;
    }

    public String getRefundId()
    {
        return refundId;
    }

    public void setRefundId(String refundId)
    {
        this.refundId = refundId;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Long getRefundAmount()
    {
        return refundAmount;
    }

    public void setRefundAmount(Long refundAmount)
    {
        this.refundAmount = refundAmount;
    }

    public Long getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(Long totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public String getSuccessTime()
    {
        return successTime;
    }

    public void setSuccessTime(String successTime)
    {
        this.successTime = successTime;
    }
}
