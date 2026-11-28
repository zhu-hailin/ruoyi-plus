package com.ruoyi.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.IWxPayOrderService;

/**
 * 后台发起退款和查询退款。小程序令牌不能调用这里。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/wx/pay")
public class WxPayRefundController
{
    @Autowired
    private IWxPayOrderService wxPayOrderService;

    @PreAuthorize("@ss.hasPermi('wx:pay:refund')")
    @PostMapping("/refund")
    public AjaxResult refund(@RequestBody RefundBody body)
    {
        return AjaxResult.success(wxPayOrderService.createRefund(body.getOutTradeNo(), body.getOutRefundNo(), body.getRefundAmount(),
                body.getReason()));
    }

    @PreAuthorize("@ss.hasPermi('wx:pay:refund')")
    @GetMapping("/refund")
    public AjaxResult query(@RequestParam("outRefundNo") String outRefundNo)
    {
        return AjaxResult.success(wxPayOrderService.queryRefund(outRefundNo));
    }

    public static class RefundBody
    {
        private String outTradeNo;

        private String outRefundNo;

        private Integer refundAmount;

        private String reason;

        public String getOutTradeNo()
        {
            return outTradeNo;
        }

        public void setOutTradeNo(String outTradeNo)
        {
            this.outTradeNo = outTradeNo;
        }

        public String getOutRefundNo()
        {
            return outRefundNo;
        }

        public void setOutRefundNo(String outRefundNo)
        {
            this.outRefundNo = outRefundNo;
        }

        public Integer getRefundAmount()
        {
            return refundAmount;
        }

        public void setRefundAmount(Integer refundAmount)
        {
            this.refundAmount = refundAmount;
        }

        public String getReason()
        {
            return reason;
        }

        public void setReason(String reason)
        {
            this.reason = reason;
        }
    }
}
