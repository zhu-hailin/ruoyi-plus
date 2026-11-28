package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 微信支付订单。wx_user_id 逻辑关联 sys_wx_user.user_id，不建物理外键。
 *
 * @author ruoyi
 */
public class WxPayOrder
{
    private Long orderId;

    private String outTradeNo;

    private String transactionId;

    private Long wxUserId;

    private String openid;

    private String description;

    private Integer amountTotal;

    private Integer payerTotal;

    private Integer refundedAmount;

    private String currency;

    private String tradeState;

    private String prepayId;

    private String attach;

    private String notifyId;

    private Date successTime;

    private Date createTime;

    private Date updateTime;

    public Long getOrderId()
    {
        return orderId;
    }

    public void setOrderId(Long orderId)
    {
        this.orderId = orderId;
    }

    public String getOutTradeNo()
    {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo)
    {
        this.outTradeNo = outTradeNo;
    }

    public String getTransactionId()
    {
        return transactionId;
    }

    public void setTransactionId(String transactionId)
    {
        this.transactionId = transactionId;
    }

    public Long getWxUserId()
    {
        return wxUserId;
    }

    public void setWxUserId(Long wxUserId)
    {
        this.wxUserId = wxUserId;
    }

    public String getOpenid()
    {
        return openid;
    }

    public void setOpenid(String openid)
    {
        this.openid = openid;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public Integer getAmountTotal()
    {
        return amountTotal;
    }

    public void setAmountTotal(Integer amountTotal)
    {
        this.amountTotal = amountTotal;
    }

    public Integer getPayerTotal()
    {
        return payerTotal;
    }

    public void setPayerTotal(Integer payerTotal)
    {
        this.payerTotal = payerTotal;
    }

    public Integer getRefundedAmount()
    {
        return refundedAmount;
    }

    public void setRefundedAmount(Integer refundedAmount)
    {
        this.refundedAmount = refundedAmount;
    }

    public String getCurrency()
    {
        return currency;
    }

    public void setCurrency(String currency)
    {
        this.currency = currency;
    }

    public String getTradeState()
    {
        return tradeState;
    }

    public void setTradeState(String tradeState)
    {
        this.tradeState = tradeState;
    }

    public String getPrepayId()
    {
        return prepayId;
    }

    public void setPrepayId(String prepayId)
    {
        this.prepayId = prepayId;
    }

    public String getAttach()
    {
        return attach;
    }

    public void setAttach(String attach)
    {
        this.attach = attach;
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

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }
}
