package com.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import com.ruoyi.system.domain.WxPayOrder;

/**
 * 微信支付订单
 *
 * @author ruoyi
 */
public interface WxPayOrderMapper
{
    @Insert("""
            insert into wx_pay_order (out_trade_no, wx_user_id, openid, description, amount_total, payer_total,
                refunded_amount, currency, trade_state, attach, create_time)
            values (#{outTradeNo}, #{wxUserId}, #{openid}, #{description}, #{amountTotal}, null,
                0, #{currency}, #{tradeState}, #{attach}, sysdate())
            """)
    int insert(WxPayOrder order);

    @Select("""
            select order_id as orderId, out_trade_no as outTradeNo, transaction_id as transactionId,
                   wx_user_id as wxUserId, openid, description, amount_total as amountTotal,
                   payer_total as payerTotal, refunded_amount as refundedAmount, currency,
                   trade_state as tradeState, prepay_id as prepayId, attach, notify_id as notifyId,
                   success_time as successTime, create_time as createTime, update_time as updateTime
            from wx_pay_order where out_trade_no = #{outTradeNo} for update
            """)
    WxPayOrder selectByOutTradeNoForUpdate(String outTradeNo);

    @Select("""
            select order_id as orderId, out_trade_no as outTradeNo, transaction_id as transactionId,
                   wx_user_id as wxUserId, openid, description, amount_total as amountTotal,
                   payer_total as payerTotal, refunded_amount as refundedAmount, currency,
                   trade_state as tradeState, prepay_id as prepayId, attach, notify_id as notifyId,
                   success_time as successTime, create_time as createTime, update_time as updateTime
            from wx_pay_order where out_trade_no = #{outTradeNo}
            """)
    WxPayOrder selectByOutTradeNo(String outTradeNo);

    @Update("""
            update wx_pay_order set prepay_id = #{prepayId}, update_time = sysdate()
            where out_trade_no = #{outTradeNo}
            """)
    int updatePrepayId(@Param("outTradeNo") String outTradeNo, @Param("prepayId") String prepayId);

    @Update("""
            update wx_pay_order
            set trade_state = #{tradeState},
                transaction_id = #{transactionId},
                payer_total = #{payerTotal},
                success_time = #{successTime},
                notify_id = #{notifyId},
                update_time = sysdate()
            where out_trade_no = #{outTradeNo}
            """)
    int updateTradeState(@Param("outTradeNo") String outTradeNo, @Param("tradeState") String tradeState,
            @Param("transactionId") String transactionId, @Param("payerTotal") Integer payerTotal,
            @Param("successTime") java.util.Date successTime, @Param("notifyId") String notifyId);

    @Update("""
            update wx_pay_order
            set refunded_amount = refunded_amount + #{amount}, update_time = sysdate()
            where out_trade_no = #{outTradeNo}
              and trade_state in ('SUCCESS', 'REFUND')
              and refunded_amount + #{amount} <= amount_total
            """)
    int reserveRefund(@Param("outTradeNo") String outTradeNo, @Param("amount") int amount);

    @Update("""
            update wx_pay_order
            set refunded_amount = refunded_amount - #{amount}, update_time = sysdate()
            where out_trade_no = #{outTradeNo} and refunded_amount >= #{amount}
            """)
    int releaseRefund(@Param("outTradeNo") String outTradeNo, @Param("amount") int amount);

    @Update("""
            update wx_pay_order set trade_state = 'REFUND', update_time = sysdate()
            where out_trade_no = #{outTradeNo} and trade_state in ('SUCCESS', 'REFUND')
            """)
    int markRefunded(String outTradeNo);
}
