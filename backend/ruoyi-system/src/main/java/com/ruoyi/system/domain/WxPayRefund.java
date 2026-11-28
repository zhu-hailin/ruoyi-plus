package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 微信支付退款。out_trade_no 逻辑关联 wx_pay_order.out_trade_no，不建物理外键。
 *
 * @author ruoyi
 */
public class WxPayRefund
{
    private Long id;

    private String outRefundNo;

    private String outTradeNo;

    private String wxRefundId;

    private String transactionId;

    private String reason;

    private Integer refundAmount;

    private Integer totalAmount;

    private String status;

    private String notifyId;

    private Date successTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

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

    public String getWxRefundId()
    {
        return wxRefundId;
    }

    public void setWxRefundId(String wxRefundId)
    {
        this.wxRefundId = wxRefundId;
    }

    public String getTransactionId()
    {
        return transactionId;
    }

    public void setTransactionId(String transactionId)
    {
        this.transactionId = transactionId;
    }

    public String getReason()
    {
        return reason;
    }

    public void setReason(String reason)
    {
        this.reason = reason;
    }

    public Integer getRefundAmount()
    {
        return refundAmount;
    }

    public void setRefundAmount(Integer refundAmount)
    {
        this.refundAmount = refundAmount;
    }

    public Integer getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getNotifyId()
    {
        return notifyId;
    }

    public void setNotifyId(String notifyId)
    {
        this.notifyId = notifyId;
    }

    public Date getSuccessTime()
    {
        return successTime;
    }

    public void setSuccessTime(Date successTime)
    {
        this.successTime = successTime;
    }
}
