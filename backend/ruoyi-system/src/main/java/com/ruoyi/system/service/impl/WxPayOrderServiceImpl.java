package com.ruoyi.system.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.regex.Pattern;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.common.wechat.WeChatMiniProgramProperties;
import com.ruoyi.common.wechat.pay.VerifiedPayNotify;
import com.ruoyi.common.wechat.pay.VerifiedRefundNotify;
import com.ruoyi.common.wechat.pay.WeChatPayCallException;
import com.ruoyi.common.wechat.pay.WeChatPayProperties;
import com.ruoyi.common.wechat.pay.WeChatPayTemplate;
import com.ruoyi.common.wechat.pay.WxJsapiPayResult;
import com.ruoyi.common.wechat.pay.WxPayOrderSnapshot;
import com.ruoyi.common.wechat.pay.WxRefundSnapshot;
import com.ruoyi.system.domain.SysWxUser;
import com.ruoyi.system.domain.WxPayOrder;
import com.ruoyi.system.domain.WxPayRefund;
import com.ruoyi.system.domain.vo.WxPayOrderView;
import com.ruoyi.system.mapper.SysWxUserMapper;
import com.ruoyi.system.mapper.WxPayNotifyMapper;
import com.ruoyi.system.mapper.WxPayOrderMapper;
import com.ruoyi.system.mapper.WxPayRefundMapper;
import com.ruoyi.system.service.IWxPayOrderService;

/**
 * 保存支付、退款状态，并在回调里按通知编号幂等更新。
 *
 * @author ruoyi
 */
@Service
public class WxPayOrderServiceImpl implements IWxPayOrderService
{
    private static final Logger log = LoggerFactory.getLogger(WxPayOrderServiceImpl.class);

    private static final Pattern TRADE_NO = Pattern.compile("^[0-9A-Za-z_\\-|*@]{6,32}$");

    private static final Pattern REFUND_NO = Pattern.compile("^[0-9A-Za-z_\\-|*@]{6,64}$");

    @Autowired
    private WeChatPayTemplate payTemplate;

    @Autowired
    private WeChatPayProperties payProperties;

    @Autowired
    private WeChatMiniProgramProperties miniappProperties;

    @Autowired
    private SysWxUserMapper wxUserMapper;

    @Autowired
    private WxPayOrderMapper orderMapper;

    @Autowired
    private WxPayRefundMapper refundMapper;

    @Autowired
    private WxPayNotifyMapper notifyMapper;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transaction;

    @PostConstruct
    public void init()
    {
        transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public WxJsapiPayResult createJsapi(Long wxUserId, String description, Integer amountTotal, String outTradeNo, String attach)
    {
        if (StringUtils.isEmpty(description) || description.getBytes(StandardCharsets.UTF_8).length > 127)
        {
            throw new ServiceException("商品描述无效");
        }
        if (amountTotal == null || amountTotal.intValue() <= 0)
        {
            throw new ServiceException("支付金额无效");
        }
        if (attach != null && attach.getBytes(StandardCharsets.UTF_8).length > 128)
        {
            throw new ServiceException("附加数据过长");
        }
        SysWxUser user = requireUser(wxUserId);
        String tradeNo = StringUtils.isEmpty(outTradeNo) ? newNo("P") : outTradeNo.trim();
        if (!TRADE_NO.matcher(tradeNo).matches())
        {
            throw new ServiceException("商户订单号无效");
        }
        String text = description.trim();
        String extra = StringUtils.isEmpty(attach) ? null : attach;
        prepareOrder(user, tradeNo, text, amountTotal, extra);
        try
        {
            WxJsapiPayResult result = payTemplate.prepay(tradeNo, text, amountTotal.intValue(), user.getOpenid(), extra);
            orderMapper.updatePrepayId(tradeNo, prepayId(result.getPackageValue()));
            return result;
        }
        catch (WeChatPayCallException e)
        {
            throw new ServiceException("微信支付下单失败");
        }
    }

    @Override
    public void close(Long wxUserId, String outTradeNo)
    {
        WxPayOrder order = requireOwn(wxUserId, outTradeNo);
        if ("SUCCESS".equals(order.getTradeState()) || "REFUND".equals(order.getTradeState()))
        {
            throw new ServiceException("订单已支付，不能关闭");
        }
        if ("CLOSED".equals(order.getTradeState()))
        {
            return;
        }
        try
        {
            payTemplate.close(order.getOutTradeNo());
            orderMapper.updateTradeState(order.getOutTradeNo(), "CLOSED", order.getTransactionId(), order.getPayerTotal(), null, null);
        }
        catch (WeChatPayCallException e)
        {
            if ("ORDERCLOSED".equals(e.getErrorCode()))
            {
                orderMapper.updateTradeState(order.getOutTradeNo(), "CLOSED", order.getTransactionId(), order.getPayerTotal(), null, null);
                return;
            }
            if ("ORDERPAID".equals(e.getErrorCode()))
            {
                syncPaid(order.getOutTradeNo());
                throw new ServiceException("订单已支付，不能关闭");
            }
            throw new ServiceException("关闭订单失败");
        }
    }

    @Override
    public WxPayOrderView getOwnOrder(Long wxUserId, String outTradeNo)
    {
        return toView(requireOwn(wxUserId, outTradeNo));
    }

    @Override
    public WxRefundSnapshot createRefund(String outTradeNo, String outRefundNo, Integer refundAmount, String reason)
    {
        if (StringUtils.isEmpty(outTradeNo))
        {
            throw new ServiceException("商户订单号不能为空");
        }
        if (refundAmount == null || refundAmount.intValue() <= 0)
        {
            throw new ServiceException("退款金额无效");
        }
        if (reason != null && reason.getBytes(StandardCharsets.UTF_8).length > 80)
        {
            throw new ServiceException("退款原因过长");
        }
        String refundNo = StringUtils.isEmpty(outRefundNo) ? newNo("R") : outRefundNo.trim();
        if (!REFUND_NO.matcher(refundNo).matches())
        {
            throw new ServiceException("商户退款单号无效");
        }
        String cause = StringUtils.isEmpty(reason) ? null : reason.trim();
        WxPayOrder order = transaction.execute(status -> reserve(outTradeNo.trim(), refundNo, refundAmount.intValue(), cause));
        WxRefundSnapshot snapshot;
        try
        {
            snapshot = payTemplate.refund(order.getOutTradeNo(), refundNo, refundAmount.intValue(), order.getAmountTotal().intValue(), cause);
        }
        catch (RuntimeException e)
        {
            refundMapper.markFailed(refundNo);
            orderMapper.releaseRefund(order.getOutTradeNo(), refundAmount.intValue());
            log.warn("退款申请未受理，outRefundNo: {}，异常类型: {}", refundNo, e.getClass().getSimpleName());
            throw new ServiceException("退款申请失败");
        }
        String status = StringUtils.isEmpty(snapshot.getStatus()) ? "PROCESSING" : snapshot.getStatus();
        try
        {
            refundMapper.updateResult(refundNo, snapshot.getRefundId(), status, parseTime(snapshot.getSuccessTime()), null);
            if ("SUCCESS".equals(status))
            {
                orderMapper.markRefunded(order.getOutTradeNo());
            }
            else if ("CLOSED".equals(status) || "ABNORMAL".equals(status))
            {
                orderMapper.releaseRefund(order.getOutTradeNo(), refundAmount.intValue());
            }
        }
        catch (RuntimeException e)
        {
            log.error("退款已受理但本地状态更新失败，outRefundNo: {}", refundNo);
            throw new ServiceException("退款已受理，本地状态更新失败，请稍后查询退款单");
        }
        snapshot.setOutRefundNo(refundNo);
        snapshot.setOutTradeNo(order.getOutTradeNo());
        snapshot.setStatus(status);
        return snapshot;
    }

    @Override
    public WxRefundSnapshot queryRefund(String outRefundNo)
    {
        if (StringUtils.isEmpty(outRefundNo) || !REFUND_NO.matcher(outRefundNo.trim()).matches())
        {
            throw new ServiceException("商户退款单号无效");
        }
        WxPayRefund local = refundMapper.selectByOutRefundNo(outRefundNo.trim());
        if (local == null)
        {
            throw new ServiceException("退款单不存在");
        }
        WxRefundSnapshot remote = payTemplate.queryRefund(local.getOutRefundNo());
        if (remote.getRefundAmount() != null && remote.getRefundAmount().longValue() != local.getRefundAmount().longValue())
        {
            throw new ServiceException("退款金额不匹配");
        }
        String status = StringUtils.isEmpty(remote.getStatus()) ? local.getStatus() : remote.getStatus();
        transaction.executeWithoutResult(tx -> applyRefundStatus(local, remote.getRefundId(), status, remote.getSuccessTime(), null));
        remote.setOutRefundNo(local.getOutRefundNo());
        remote.setOutTradeNo(local.getOutTradeNo());
        remote.setStatus(status);
        return remote;
    }

    @Override
    public void handlePayNotice(VerifiedPayNotify notify)
    {
        WxPayOrderSnapshot tx = notify.getTransaction();
        if (tx == null || StringUtils.isEmpty(tx.getOutTradeNo()))
        {
            throw new ServiceException("支付通知缺少订单号");
        }
        if (!payProperties.getMchId().trim().equals(tx.getMchid()) || !miniappProperties.getAppid().trim().equals(tx.getAppid()))
        {
            throw new ServiceException("支付通知商户信息不匹配");
        }
        transaction.executeWithoutResult(status -> {
            if (notifyMapper.insertIgnore(notify.getNotifyId(), notify.getEventType(), tx.getOutTradeNo()) == 0)
            {
                return;
            }
            WxPayOrder order = orderMapper.selectByOutTradeNoForUpdate(tx.getOutTradeNo());
            if (order == null)
            {
                throw new ServiceException("支付订单不存在");
            }
            if (tx.getTotal() == null || !tx.getTotal().equals(order.getAmountTotal()))
            {
                throw new ServiceException("支付金额不匹配");
            }
            if (StringUtils.isNotEmpty(tx.getOpenid()) && !tx.getOpenid().equals(order.getOpenid()))
            {
                throw new ServiceException("支付用户不匹配");
            }
            if ("SUCCESS".equals(order.getTradeState()) || "REFUND".equals(order.getTradeState()))
            {
                return;
            }
            if ("SUCCESS".equals(tx.getTradeState()))
            {
                if (StringUtils.isEmpty(tx.getTransactionId()))
                {
                    throw new ServiceException("支付通知缺少微信订单号");
                }
                orderMapper.updateTradeState(order.getOutTradeNo(), "SUCCESS", tx.getTransactionId(), tx.getPayerTotal(),
                        parseTime(tx.getSuccessTime()), notify.getNotifyId());
                return;
            }
            if ("CLOSED".equals(tx.getTradeState()) || "PAYERROR".equals(tx.getTradeState()) || "REVOKED".equals(tx.getTradeState()))
            {
                orderMapper.updateTradeState(order.getOutTradeNo(), tx.getTradeState(), tx.getTransactionId(), tx.getPayerTotal(), null,
                        notify.getNotifyId());
            }
        });
    }

    @Override
    public void handleRefundNotice(VerifiedRefundNotify notify)
    {
        WxRefundSnapshot refund = notify.getRefund();
        if (refund == null || StringUtils.isEmpty(refund.getOutRefundNo()))
        {
            throw new ServiceException("退款通知缺少退款单号");
        }
        transaction.executeWithoutResult(status -> {
            if (notifyMapper.insertIgnore(notify.getNotifyId(), notify.getEventType(), refund.getOutTradeNo()) == 0)
            {
                return;
            }
            WxPayRefund local = refundMapper.selectByOutRefundNoForUpdate(refund.getOutRefundNo());
            if (local == null)
            {
                throw new ServiceException("退款单不存在");
            }
            if (StringUtils.isNotEmpty(refund.getOutTradeNo()) && !refund.getOutTradeNo().equals(local.getOutTradeNo()))
            {
                throw new ServiceException("退款通知订单号不匹配");
            }
            if (refund.getRefundAmount() != null && refund.getRefundAmount().longValue() != local.getRefundAmount().longValue())
            {
                throw new ServiceException("退款金额不匹配");
            }
            applyRefundStatus(local, refund.getRefundId(), refund.getStatus(), refund.getSuccessTime(), notify.getNotifyId());
        });
    }

    private void applyRefundStatus(WxPayRefund local, String wxRefundId, String next, String successTime, String notifyId)
    {
        if ("SUCCESS".equals(local.getStatus()) || "FAILED".equals(local.getStatus()) || "CLOSED".equals(local.getStatus()))
        {
            return;
        }
        if ("SUCCESS".equals(next))
        {
            refundMapper.updateResult(local.getOutRefundNo(), wxRefundId, "SUCCESS", parseTime(successTime), notifyId);
            orderMapper.markRefunded(local.getOutTradeNo());
            return;
        }
        if ("CLOSED".equals(next) || "ABNORMAL".equals(next))
        {
            if ("PROCESSING".equals(local.getStatus()))
            {
                refundMapper.updateResult(local.getOutRefundNo(), wxRefundId, next, parseTime(successTime), notifyId);
                orderMapper.releaseRefund(local.getOutTradeNo(), local.getRefundAmount().intValue());
            }
            return;
        }
        if (StringUtils.isNotEmpty(next) && !next.equals(local.getStatus()))
        {
            refundMapper.updateResult(local.getOutRefundNo(), wxRefundId, next, null, notifyId);
        }
    }

    private WxPayOrder reserve(String outTradeNo, String refundNo, int refundAmount, String reason)
    {
        WxPayOrder order = orderMapper.selectByOutTradeNoForUpdate(outTradeNo);
        if (order == null)
        {
            throw new ServiceException("支付订单不存在");
        }
        if (!"SUCCESS".equals(order.getTradeState()) && !"REFUND".equals(order.getTradeState()))
        {
            throw new ServiceException("订单未支付，不能退款");
        }
        if (orderMapper.reserveRefund(outTradeNo, refundAmount) != 1)
        {
            throw new ServiceException("退款金额超过可退余额");
        }
        WxPayRefund refund = new WxPayRefund();
        refund.setOutRefundNo(refundNo);
        refund.setOutTradeNo(outTradeNo);
        refund.setReason(reason);
        refund.setRefundAmount(Integer.valueOf(refundAmount));
        refund.setTotalAmount(order.getAmountTotal());
        refund.setStatus("PROCESSING");
        try
        {
            refundMapper.insert(refund);
        }
        catch (DuplicateKeyException e)
        {
            throw new ServiceException("商户退款单号已存在");
        }
        return order;
    }

    private void prepareOrder(SysWxUser user, String tradeNo, String description, Integer amountTotal, String attach)
    {
        transaction.executeWithoutResult(status -> {
            WxPayOrder existing = orderMapper.selectByOutTradeNoForUpdate(tradeNo);
            if (existing == null)
            {
                WxPayOrder order = new WxPayOrder();
                order.setOutTradeNo(tradeNo);
                order.setWxUserId(user.getUserId());
                order.setOpenid(user.getOpenid());
                order.setDescription(description);
                order.setAmountTotal(amountTotal);
                order.setCurrency("CNY");
                order.setTradeState("NOTPAY");
                order.setAttach(attach);
                try
                {
                    orderMapper.insert(order);
                }
                catch (DuplicateKeyException e)
                {
                    existing = orderMapper.selectByOutTradeNoForUpdate(tradeNo);
                    assertReusable(existing, user, amountTotal);
                }
                return;
            }
            assertReusable(existing, user, amountTotal);
        });
    }

    private void assertReusable(WxPayOrder existing, SysWxUser user, Integer amountTotal)
    {
        if (existing == null)
        {
            throw new ServiceException("支付订单保存失败");
        }
        if (!user.getUserId().equals(existing.getWxUserId()))
        {
            throw new ServiceException("订单用户不一致");
        }
        if (!amountTotal.equals(existing.getAmountTotal()))
        {
            throw new ServiceException("订单金额不一致");
        }
        if ("SUCCESS".equals(existing.getTradeState()) || "REFUND".equals(existing.getTradeState()))
        {
            throw new ServiceException("订单已支付");
        }
        if ("CLOSED".equals(existing.getTradeState()))
        {
            throw new ServiceException("订单已关闭");
        }
    }

    private void syncPaid(String outTradeNo)
    {
        try
        {
            WxPayOrderSnapshot snapshot = payTemplate.queryByOutTradeNo(outTradeNo);
            if (snapshot != null && "SUCCESS".equals(snapshot.getTradeState()))
            {
                orderMapper.updateTradeState(outTradeNo, "SUCCESS", snapshot.getTransactionId(), snapshot.getPayerTotal(),
                        parseTime(snapshot.getSuccessTime()), null);
            }
        }
        catch (RuntimeException e)
        {
            log.warn("支付成功后的查单失败，outTradeNo: {}", outTradeNo);
        }
    }

    private WxPayOrder requireOwn(Long wxUserId, String outTradeNo)
    {
        requireUser(wxUserId);
        if (StringUtils.isEmpty(outTradeNo) || !TRADE_NO.matcher(outTradeNo.trim()).matches())
        {
            throw new ServiceException("商户订单号无效");
        }
        WxPayOrder order = orderMapper.selectByOutTradeNo(outTradeNo.trim());
        if (order == null || !wxUserId.equals(order.getWxUserId()))
        {
            throw new ServiceException("支付订单不存在");
        }
        return order;
    }

    private SysWxUser requireUser(Long wxUserId)
    {
        if (wxUserId == null)
        {
            throw new ServiceException("请先登录", 401);
        }
        SysWxUser user = wxUserMapper.selectById(wxUserId);
        if (user == null)
        {
            throw new ServiceException("请先登录", 401);
        }
        if (UserConstants.USER_DISABLE.equals(user.getStatus()))
        {
            throw new ServiceException("微信用户已停用", 403);
        }
        return user;
    }

    private WxPayOrderView toView(WxPayOrder order)
    {
        WxPayOrderView view = new WxPayOrderView();
        view.setOutTradeNo(order.getOutTradeNo());
        view.setDescription(order.getDescription());
        view.setAmountTotal(order.getAmountTotal());
        view.setRefundedAmount(order.getRefundedAmount());
        view.setTradeState(order.getTradeState());
        view.setSuccessTime(order.getSuccessTime());
        return view;
    }

    private String newNo(String prefix)
    {
        return prefix + DateUtils.dateTimeNow() + IdUtils.fastSimpleUUID().substring(0, 8);
    }

    private String prepayId(String packageValue)
    {
        if (packageValue != null && packageValue.startsWith("prepay_id="))
        {
            return packageValue.substring("prepay_id=".length());
        }
        return packageValue;
    }

    private Date parseTime(String value)
    {
        if (StringUtils.isEmpty(value))
        {
            return null;
        }
        try
        {
            return Date.from(OffsetDateTime.parse(value).toInstant());
        }
        catch (DateTimeParseException e)
        {
            log.warn("微信支付时间无法解析");
            return null;
        }
    }
}
