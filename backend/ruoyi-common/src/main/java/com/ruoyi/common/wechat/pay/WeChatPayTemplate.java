package com.ruoyi.common.wechat.pay;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.wechat.WeChatMiniProgramProperties;
import com.wechat.pay.java.core.exception.HttpException;
import com.wechat.pay.java.core.exception.MalformedMessageException;
import com.wechat.pay.java.core.exception.ValidationException;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.CloseOrderRequest;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import com.wechat.pay.java.service.payments.jsapi.model.QueryOrderByOutTradeNoRequest;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.model.TransactionPayer;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.AmountReq;
import com.wechat.pay.java.service.refund.model.CreateRequest;
import com.wechat.pay.java.service.refund.model.QueryByOutRefundNoRequest;
import com.wechat.pay.java.service.refund.model.Refund;

/**
 * 微信支付 APIv3：小程序下单、查单、关单和退款。回调验签在 {@link WeChatPayNotifyVerifier}。
 *
 * @author ruoyi
 */
@Component
public class WeChatPayTemplate
{
    private static final Logger log = LoggerFactory.getLogger(WeChatPayTemplate.class);

    @Autowired
    private WeChatPayProperties properties;

    @Autowired
    private WeChatMiniProgramProperties miniappProperties;

    private JsapiServiceExtension jsapi;

    private RefundService refundService;

    @PostConstruct
    public void init()
    {
        if (!properties.isEnabled())
        {
            return;
        }
        properties.validate(miniappProperties.getAppid());
        com.wechat.pay.java.core.RSAPublicKeyConfig config = properties.toConfig();
        jsapi = new JsapiServiceExtension.Builder().config(config).build();
        refundService = new RefundService.Builder().config(config).build();
    }

    public WxJsapiPayResult prepay(String outTradeNo, String description, int amountTotal, String openid, String attach)
    {
        requireEnabled();
        PrepayRequest request = new PrepayRequest();
        request.setAppid(miniappProperties.getAppid().trim());
        request.setMchid(properties.getMchId().trim());
        request.setDescription(description);
        request.setOutTradeNo(outTradeNo);
        request.setNotifyUrl(properties.getNotifyUrl().trim());
        request.setTimeExpire(expireTime());
        Amount amount = new Amount();
        amount.setTotal(amountTotal);
        amount.setCurrency("CNY");
        request.setAmount(amount);
        Payer payer = new Payer();
        payer.setOpenid(openid);
        request.setPayer(payer);
        if (StringUtils.isNotEmpty(attach))
        {
            request.setAttach(attach);
        }
        PrepayWithRequestPaymentResponse response = call(() -> jsapi.prepayWithRequestPayment(request), "下单");
        WxJsapiPayResult result = new WxJsapiPayResult();
        result.setOutTradeNo(outTradeNo);
        result.setAppId(response.getAppId());
        result.setTimeStamp(response.getTimeStamp());
        result.setNonceStr(response.getNonceStr());
        result.setPackageValue(response.getPackageVal());
        result.setSignType(response.getSignType());
        result.setPaySign(response.getPaySign());
        return result;
    }

    public WxPayOrderSnapshot queryByOutTradeNo(String outTradeNo)
    {
        requireEnabled();
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setMchid(properties.getMchId().trim());
        request.setOutTradeNo(outTradeNo);
        return toOrder(call(() -> jsapi.queryOrderByOutTradeNo(request), "查单"));
    }

    public void close(String outTradeNo)
    {
        requireEnabled();
        CloseOrderRequest request = new CloseOrderRequest();
        request.setMchid(properties.getMchId().trim());
        request.setOutTradeNo(outTradeNo);
        call(() -> {
            jsapi.closeOrder(request);
            return Boolean.TRUE;
        }, "关单");
    }

    public WxRefundSnapshot refund(String outTradeNo, String outRefundNo, int refundAmount, int totalAmount, String reason)
    {
        requireEnabled();
        CreateRequest request = new CreateRequest();
        request.setOutTradeNo(outTradeNo);
        request.setOutRefundNo(outRefundNo);
        request.setNotifyUrl(properties.getRefundNotifyUrl().trim());
        if (StringUtils.isNotEmpty(reason))
        {
            request.setReason(reason);
        }
        AmountReq amount = new AmountReq();
        amount.setRefund(Long.valueOf(refundAmount));
        amount.setTotal(Long.valueOf(totalAmount));
        amount.setCurrency("CNY");
        request.setAmount(amount);
        return toRefund(call(() -> refundService.create(request), "退款"));
    }

    public WxRefundSnapshot queryRefund(String outRefundNo)
    {
        requireEnabled();
        QueryByOutRefundNoRequest request = new QueryByOutRefundNoRequest();
        request.setOutRefundNo(outRefundNo);
        return toRefund(call(() -> refundService.queryByOutRefundNo(request), "查询退款"));
    }

    private String expireTime()
    {
        int minutes = properties.getExpireMinutes() > 0 ? properties.getExpireMinutes() : 120;
        return OffsetDateTime.now().plusMinutes(minutes).truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    private void requireEnabled()
    {
        if (!properties.isEnabled() || jsapi == null || refundService == null)
        {
            throw new ServiceException("微信支付未启用");
        }
    }

    private <T> T call(java.util.function.Supplier<T> action, String actionName)
    {
        try
        {
            return action.get();
        }
        catch (com.wechat.pay.java.core.exception.ServiceException e)
        {
            log.error("微信支付{}失败，httpStatus: {}, errorCode: {}", actionName, e.getHttpStatusCode(), e.getErrorCode());
            throw new WeChatPayCallException(e.getErrorCode(), "微信支付" + actionName + "失败");
        }
        catch (HttpException | ValidationException | MalformedMessageException e)
        {
            log.error("微信支付{}失败，异常类型: {}", actionName, e.getClass().getSimpleName());
            throw new ServiceException("微信支付" + actionName + "失败");
        }
    }

    private WxPayOrderSnapshot toOrder(Transaction transaction)
    {
        WxPayOrderSnapshot snapshot = new WxPayOrderSnapshot();
        snapshot.setOutTradeNo(transaction.getOutTradeNo());
        snapshot.setTransactionId(transaction.getTransactionId());
        if (transaction.getTradeState() != null)
        {
            snapshot.setTradeState(transaction.getTradeState().name());
        }
        snapshot.setAppid(transaction.getAppid());
        snapshot.setMchid(transaction.getMchid());
        snapshot.setSuccessTime(transaction.getSuccessTime());
        TransactionPayer payer = transaction.getPayer();
        if (payer != null)
        {
            snapshot.setOpenid(payer.getOpenid());
        }
        if (transaction.getAmount() != null)
        {
            snapshot.setTotal(transaction.getAmount().getTotal());
            snapshot.setPayerTotal(transaction.getAmount().getPayerTotal());
        }
        return snapshot;
    }

    private WxRefundSnapshot toRefund(Refund refund)
    {
        WxRefundSnapshot snapshot = new WxRefundSnapshot();
        snapshot.setOutRefundNo(refund.getOutRefundNo());
        snapshot.setOutTradeNo(refund.getOutTradeNo());
        snapshot.setRefundId(refund.getRefundId());
        snapshot.setSuccessTime(refund.getSuccessTime());
        if (refund.getStatus() != null)
        {
            snapshot.setStatus(refund.getStatus().name());
        }
        if (refund.getAmount() != null)
        {
            snapshot.setRefundAmount(refund.getAmount().getRefund());
            snapshot.setTotalAmount(refund.getAmount().getTotal());
        }
        return snapshot;
    }
}
