package com.ruoyi.common.wechat.pay;

/**
 * 回调验签、解密或重放检查失败。status 是应答给微信支付的 HTTP 状态码。
 *
 * @author ruoyi
 */
public class WeChatPayNotifyException extends RuntimeException
{
    private static final long serialVersionUID = 1L;

    private final int status;

    public WeChatPayNotifyException(int status, String message)
    {
        super(message);
        this.status = status;
    }

    public int getStatus()
    {
        return status;
    }
}
