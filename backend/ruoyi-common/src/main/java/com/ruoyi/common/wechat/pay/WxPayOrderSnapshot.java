package com.ruoyi.common.wechat.pay;

/**
 * 微信支付查单结果，只保留后续更新本地订单需要的字段。
 *
 * @author ruoyi
 */
public class WxPayOrderSnapshot
{
    private String outTradeNo;

    private String transactionId;

    private String tradeState;

    private String appid;

    private String mchid;

    private String openid;

    private Integer total;

    private Integer payerTotal;

    private String successTime;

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

    public String getTradeState()
    {
        return tradeState;
    }

    public void setTradeState(String tradeState)
    {
        this.tradeState = tradeState;
    }

    public String getAppid()
    {
        return appid;
    }

    public void setAppid(String appid)
    {
        this.appid = appid;
    }

    public String getMchid()
    {
        return mchid;
    }

    public void setMchid(String mchid)
    {
        this.mchid = mchid;
    }

    public String getOpenid()
    {
        return openid;
    }

    public void setOpenid(String openid)
    {
        this.openid = openid;
    }

    public Integer getTotal()
    {
        return total;
    }

    public void setTotal(Integer total)
    {
        this.total = total;
    }

    public Integer getPayerTotal()
    {
        return payerTotal;
    }

    public void setPayerTotal(Integer payerTotal)
    {
        this.payerTotal = payerTotal;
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
