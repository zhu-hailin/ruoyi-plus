package com.ruoyi.common.wechat.pay;

/**
 * 微信支付接口调用失败。errorCode 是微信返回的错误码，便于关闭订单等分支处理。
 *
 * @author ruoyi
 */
public class WeChatPayCallException extends RuntimeException
{
    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public WeChatPayCallException(String errorCode, String message)
    {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode()
    {
        return errorCode;
    }
}
