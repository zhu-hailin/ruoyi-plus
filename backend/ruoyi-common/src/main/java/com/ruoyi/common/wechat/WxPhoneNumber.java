package com.ruoyi.common.wechat;

/**
 * getPhoneNumber 返回的手机号。不包含水印里的调试信息。
 *
 * @author ruoyi
 */
public class WxPhoneNumber
{
    private String phoneNumber;

    private String purePhoneNumber;

    private String countryCode;

    public String getPhoneNumber()
    {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber)
    {
        this.phoneNumber = phoneNumber;
    }

    public String getPurePhoneNumber()
    {
        return purePhoneNumber;
    }

    public void setPurePhoneNumber(String purePhoneNumber)
    {
        this.purePhoneNumber = purePhoneNumber;
    }

    public String getCountryCode()
    {
        return countryCode;
    }

    public void setCountryCode(String countryCode)
    {
        this.countryCode = countryCode;
    }
}
