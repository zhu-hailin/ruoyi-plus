package com.ruoyi.common.wechat.pay;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 小程序 wx.requestPayment 需要的参数。
 *
 * @author ruoyi
 */
public class WxJsapiPayResult
{
    private String outTradeNo;

    private String appId;

    private String timeStamp;

    private String nonceStr;

    private String packageValue;

    private String signType;

    private String paySign;

    public String getOutTradeNo()
    {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo)
    {
        this.outTradeNo = outTradeNo;
    }

    public String getAppId()
    {
        return appId;
    }

    public void setAppId(String appId)
    {
        this.appId = appId;
    }

    public String getTimeStamp()
    {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp)
    {
        this.timeStamp = timeStamp;
    }

    public String getNonceStr()
    {
        return nonceStr;
    }

    public void setNonceStr(String nonceStr)
    {
        this.nonceStr = nonceStr;
    }

    @JsonProperty("package")
    public String getPackageValue()
    {
        return packageValue;
    }

    public void setPackageValue(String packageValue)
    {
        this.packageValue = packageValue;
    }

    public String getSignType()
    {
        return signType;
    }

    public void setSignType(String signType)
    {
        this.signType = signType;
    }

    public String getPaySign()
    {
        return paySign;
    }

    public void setPaySign(String paySign)
    {
        this.paySign = paySign;
    }
}
