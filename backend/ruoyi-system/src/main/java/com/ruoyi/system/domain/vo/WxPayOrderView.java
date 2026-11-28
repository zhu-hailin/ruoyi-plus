package com.ruoyi.system.domain.vo;

import java.util.Date;

/**
 * 返回给小程序的支付订单，不包含 openid。
 *
 * @author ruoyi
 */
public class WxPayOrderView
{
    private String outTradeNo;

    private String description;

    private Integer amountTotal;

    private Integer refundedAmount;

    private String tradeState;

    private Date successTime;

    public String getOutTradeNo()
    {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo)
    {
        this.outTradeNo = outTradeNo;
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

    public Integer getRefundedAmount()
    {
        return refundedAmount;
    }

    public void setRefundedAmount(Integer refundedAmount)
    {
        this.refundedAmount = refundedAmount;
    }

    public String getTradeState()
    {
        return tradeState;
    }

    public void setTradeState(String tradeState)
    {
        this.tradeState = tradeState;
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
