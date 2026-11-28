package com.ruoyi.common.wechat.pay;

import java.time.Duration;
import java.time.Instant;
import java.util.function.LongSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.wechat.WeChatMiniProgramProperties;
import com.wechat.pay.java.core.exception.DecryptionException;
import com.wechat.pay.java.core.exception.MalformedMessageException;
import com.wechat.pay.java.core.exception.ValidationException;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.model.TransactionPayer;
import com.wechat.pay.java.service.refund.model.RefundNotification;

/**
 * 校验微信支付回调：时间窗、公钥序列号、签名、报文解密，以及随机串重放。
 * 官方 SDK 的验签不保存随机串，重放检查放在验签通过之后。
 *
 * @author ruoyi
 */
@Component
public class WeChatPayNotifyVerifier
{
    private static final Logger log = LoggerFactory.getLogger(WeChatPayNotifyVerifier.class);

    /** 微信支付建议拒绝偏离当前时间 5 分钟以上的回调。 */
    public static final long MAX_SKEW_SECONDS = 300L;

    private final boolean enabled;

    private final NotificationParser parser;

    private final String publicKeyId;

    private final NotifyReplayStore replayStore;

    private final LongSupplier clock;

    @Autowired
    public WeChatPayNotifyVerifier(WeChatPayProperties properties, WeChatMiniProgramProperties miniappProperties,
            RedisNotifyReplayStore replayStore)
    {
        this.replayStore = replayStore;
        this.clock = () -> Instant.now().getEpochSecond();
        if (!properties.isEnabled())
        {
            this.enabled = false;
            this.parser = null;
            this.publicKeyId = null;
            return;
        }
        properties.validate(miniappProperties.getAppid());
        this.parser = new NotificationParser(properties.toConfig());
        this.publicKeyId = properties.getPublicKeyId().trim();
        this.enabled = true;
    }

    /**
     * 测试直接传入验签器，不读取配置文件。
     */
    public WeChatPayNotifyVerifier(NotificationParser parser, String publicKeyId, NotifyReplayStore replayStore, LongSupplier clock)
    {
        this.enabled = true;
        this.parser = parser;
        this.publicKeyId = publicKeyId;
        this.replayStore = replayStore;
        this.clock = clock;
    }

    public VerifiedPayNotify parsePayment(String serial, String timestamp, String nonce, String signature, String body)
    {
        Transaction transaction = parse(serial, timestamp, nonce, signature, body, Transaction.class);
        JSONObject envelope = envelope(body);
        VerifiedPayNotify notify = new VerifiedPayNotify();
        notify.setNotifyId(envelope.getString("id"));
        notify.setEventType(envelope.getString("event_type"));
        notify.setTransaction(toOrder(transaction));
        return notify;
    }

    public VerifiedRefundNotify parseRefund(String serial, String timestamp, String nonce, String signature, String body)
    {
        RefundNotification refund = parse(serial, timestamp, nonce, signature, body, RefundNotification.class);
        JSONObject envelope = envelope(body);
        VerifiedRefundNotify notify = new VerifiedRefundNotify();
        notify.setNotifyId(envelope.getString("id"));
        notify.setEventType(envelope.getString("event_type"));
        notify.setRefund(toRefund(refund));
        return notify;
    }

    /**
     * 先验签和解密，再占用随机串。验签失败不会把随机串写进缓存。
     */
    public <T> T parse(String serial, String timestamp, String nonce, String signature, String body, Class<T> type)
    {
        if (!enabled)
        {
            throw new WeChatPayNotifyException(503, "微信支付未启用");
        }
        if (StringUtils.isEmpty(body) || body.length() > 1_048_576)
        {
            throw new WeChatPayNotifyException(400, "回调报文无效");
        }
        if (StringUtils.isEmpty(serial) || serial.length() > 128 || StringUtils.isEmpty(timestamp) || !timestamp.matches("[0-9]{1,16}")
                || StringUtils.isEmpty(nonce) || nonce.length() > 128 || StringUtils.isEmpty(signature) || signature.length() > 2048)
        {
            throw new WeChatPayNotifyException(401, "回调签名头无效");
        }
        long ts = Long.parseLong(timestamp);
        if (Math.abs(clock.getAsLong() - ts) > MAX_SKEW_SECONDS)
        {
            throw new WeChatPayNotifyException(401, "回调已过期");
        }
        if (!publicKeyId.equals(serial))
        {
            log.warn("微信支付回调公钥序列号不匹配");
            throw new WeChatPayNotifyException(401, "回调签名无效");
        }
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serial)
                .timestamp(timestamp)
                .nonce(nonce)
                .signature(signature)
                .body(body)
                .build();
        T payload;
        try
        {
            payload = parser.parse(requestParam, type);
        }
        catch (ValidationException e)
        {
            log.warn("微信支付回调验签失败");
            throw new WeChatPayNotifyException(401, "回调签名无效");
        }
        catch (MalformedMessageException | DecryptionException e)
        {
            log.warn("微信支付回调报文无法解密");
            throw new WeChatPayNotifyException(400, "回调报文无法解密");
        }
        catch (IllegalArgumentException e)
        {
            log.warn("微信支付回调签名无法解析");
            throw new WeChatPayNotifyException(401, "回调签名无效");
        }
        if (!replayStore.rememberNonce(serial, nonce, Duration.ofSeconds(MAX_SKEW_SECONDS * 2)))
        {
            throw new WeChatPayNotifyException(401, "回调重复");
        }
        return payload;
    }

    private JSONObject envelope(String body)
    {
        JSONObject envelope;
        try
        {
            envelope = JSON.parseObject(body);
        }
        catch (RuntimeException e)
        {
            throw new WeChatPayNotifyException(400, "回调报文无效");
        }
        if (envelope == null || StringUtils.isEmpty(envelope.getString("id")) || envelope.getString("id").length() > 64)
        {
            throw new WeChatPayNotifyException(400, "回调通知编号无效");
        }
        String eventType = envelope.getString("event_type");
        if (eventType != null && eventType.length() > 64)
        {
            throw new WeChatPayNotifyException(400, "回调通知类型无效");
        }
        return envelope;
    }

    private WxPayOrderSnapshot toOrder(Transaction transaction)
    {
        if (transaction == null || transaction.getTradeState() == null)
        {
            throw new WeChatPayNotifyException(400, "支付通知内容不完整");
        }
        WxPayOrderSnapshot snapshot = new WxPayOrderSnapshot();
        snapshot.setOutTradeNo(transaction.getOutTradeNo());
        snapshot.setTransactionId(transaction.getTransactionId());
        snapshot.setTradeState(transaction.getTradeState().name());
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

    private WxRefundSnapshot toRefund(RefundNotification refund)
    {
        if (refund == null || refund.getRefundStatus() == null)
        {
            throw new WeChatPayNotifyException(400, "退款通知内容不完整");
        }
        WxRefundSnapshot snapshot = new WxRefundSnapshot();
        snapshot.setOutTradeNo(refund.getOutTradeNo());
        snapshot.setOutRefundNo(refund.getOutRefundNo());
        snapshot.setRefundId(refund.getRefundId());
        snapshot.setStatus(refund.getRefundStatus().name());
        snapshot.setSuccessTime(refund.getSuccessTime());
        if (refund.getAmount() != null)
        {
            snapshot.setRefundAmount(refund.getAmount().getRefund());
            snapshot.setTotalAmount(refund.getAmount().getTotal());
        }
        return snapshot;
    }
}
