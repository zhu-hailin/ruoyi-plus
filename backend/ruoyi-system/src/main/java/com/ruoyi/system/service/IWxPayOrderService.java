package com.ruoyi.system.service;

import com.ruoyi.common.wechat.pay.VerifiedPayNotify;
import com.ruoyi.common.wechat.pay.VerifiedRefundNotify;
import com.ruoyi.common.wechat.pay.WxJsapiPayResult;
import com.ruoyi.common.wechat.pay.WxRefundSnapshot;
import com.ruoyi.system.domain.vo.WxPayOrderView;

/**
 * 微信支付订单和退款的本地状态。微信接口调用在 WeChatPayTemplate。
 *
 * @author ruoyi
 */
public interface IWxPayOrderService
{
    WxJsapiPayResult createJsapi(Long wxUserId, String description, Integer amountTotal, String outTradeNo, String attach);

    void close(Long wxUserId, String outTradeNo);

    WxPayOrderView getOwnOrder(Long wxUserId, String outTradeNo);

    WxRefundSnapshot createRefund(String outTradeNo, String outRefundNo, Integer refundAmount, String reason);

    WxRefundSnapshot queryRefund(String outRefundNo);

    void handlePayNotice(VerifiedPayNotify notify);

    void handleRefundNotice(VerifiedRefundNotify notify);
}
