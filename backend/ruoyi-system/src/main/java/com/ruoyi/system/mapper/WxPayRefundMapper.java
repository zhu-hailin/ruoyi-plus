package com.ruoyi.system.mapper;

import java.util.Date;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import com.ruoyi.system.domain.WxPayRefund;

/**
 * 微信支付退款
 *
 * @author ruoyi
 */
public interface WxPayRefundMapper
{
    @Insert("""
            insert into wx_pay_refund (out_refund_no, out_trade_no, reason, refund_amount, total_amount, status, create_time)
            values (#{outRefundNo}, #{outTradeNo}, #{reason}, #{refundAmount}, #{totalAmount}, #{status}, sysdate())
            """)
    int insert(WxPayRefund refund);

    @Select("""
            select id, out_refund_no as outRefundNo, out_trade_no as outTradeNo, wx_refund_id as wxRefundId,
                   transaction_id as transactionId, reason, refund_amount as refundAmount, total_amount as totalAmount,
                   status, notify_id as notifyId, success_time as successTime
            from wx_pay_refund where out_refund_no = #{outRefundNo} for update
            """)
    WxPayRefund selectByOutRefundNoForUpdate(String outRefundNo);

    @Select("""
            select id, out_refund_no as outRefundNo, out_trade_no as outTradeNo, wx_refund_id as wxRefundId,
                   transaction_id as transactionId, reason, refund_amount as refundAmount, total_amount as totalAmount,
                   status, notify_id as notifyId, success_time as successTime
            from wx_pay_refund where out_refund_no = #{outRefundNo}
            """)
    WxPayRefund selectByOutRefundNo(String outRefundNo);

    @Update("""
            update wx_pay_refund
            set wx_refund_id = #{wxRefundId}, status = #{status}, success_time = #{successTime},
                notify_id = #{notifyId}, update_time = sysdate()
            where out_refund_no = #{outRefundNo}
            """)
    int updateResult(@Param("outRefundNo") String outRefundNo, @Param("wxRefundId") String wxRefundId,
            @Param("status") String status, @Param("successTime") Date successTime, @Param("notifyId") String notifyId);

    @Update("""
            update wx_pay_refund set status = 'FAILED', update_time = sysdate()
            where out_refund_no = #{outRefundNo} and status = 'PROCESSING'
            """)
    int markFailed(String outRefundNo);
}
