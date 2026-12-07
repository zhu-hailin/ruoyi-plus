package com.ruoyi.web.controller.wx;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.wechat.pay.WeChatPayNotifyException;
import com.ruoyi.common.wechat.pay.WeChatPayNotifyVerifier;
import com.ruoyi.framework.interceptor.WxUserAuthInterceptor;
import com.ruoyi.system.domain.vo.WxUserProfile;
import com.ruoyi.system.service.IWxPayOrderService;

/**
 * 小程序支付入口。下单和查单走小程序令牌，回调只做验签。
 *
 * @author ruoyi
 */
@Anonymous
@RestController
public class WxPayController
{
    private static final Logger log = LoggerFactory.getLogger(WxPayController.class);

    @Autowired
    private IWxPayOrderService wxPayOrderService;

    @Autowired
    private WeChatPayNotifyVerifier notifyVerifier;

    @PostMapping("/wx/pay/jsapi")
    public AjaxResult jsapi(@RequestBody JsapiBody body, HttpServletRequest request)
    {
        WxUserProfile profile = currentUser(request);
        return AjaxResult.success(wxPayOrderService.createJsapi(profile.getUserId(), body.getDescription(), body.getAmountTotal(),
                body.getOutTradeNo(), body.getAttach()));
    }

    @PostMapping("/wx/pay/close")
    public AjaxResult close(@RequestBody TradeNoBody body, HttpServletRequest request)
    {
        wxPayOrderService.close(currentUser(request).getUserId(), body.getOutTradeNo());
        return AjaxResult.success();
    }

    @GetMapping("/wx/pay/order")
    public AjaxResult order(@RequestParam("outTradeNo") String outTradeNo, HttpServletRequest request)
    {
        return AjaxResult.success(wxPayOrderService.getOwnOrder(currentUser(request).getUserId(), outTradeNo));
    }

    @PostMapping("/wx/pay/notify")
    public ResponseEntity<Map<String, String>> payNotify(HttpServletRequest request) throws IOException
    {
        return accept(request, true);
    }

    @PostMapping("/wx/pay/refund/notify")
    public ResponseEntity<Map<String, String>> refundNotify(HttpServletRequest request) throws IOException
    {
        return accept(request, false);
    }

    private ResponseEntity<Map<String, String>> accept(HttpServletRequest request, boolean payment) throws IOException
    {
        try
        {
            String body = readBody(request);
            if (payment)
            {
                wxPayOrderService.handlePayNotice(notifyVerifier.parsePayment(header(request, "Wechatpay-Serial"),
                        header(request, "Wechatpay-Timestamp"), header(request, "Wechatpay-Nonce"),
                        header(request, "Wechatpay-Signature"), body));
            }
            else
            {
                wxPayOrderService.handleRefundNotice(notifyVerifier.parseRefund(header(request, "Wechatpay-Serial"),
                        header(request, "Wechatpay-Timestamp"), header(request, "Wechatpay-Nonce"),
                        header(request, "Wechatpay-Signature"), body));
            }
            return ResponseEntity.noContent().build();
        }
        catch (WeChatPayNotifyException e)
        {
            return fail(e.getStatus(), e.getMessage());
        }
        catch (ServiceException e)
        {
            log.error("微信支付回调处理失败: {}", e.getMessage());
            return fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "处理失败");
        }
        catch (RuntimeException e)
        {
            log.error("微信支付回调处理失败，异常类型: {}", e.getClass().getSimpleName());
            return fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "处理失败");
        }
    }

    private String readBody(HttpServletRequest request) throws IOException
    {
        byte[] bytes = request.getInputStream().readNBytes(1_048_577);
        if (bytes.length >= 1_048_577)
        {
            throw new WeChatPayNotifyException(HttpStatus.BAD_REQUEST.value(), "回调报文过大");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private ResponseEntity<Map<String, String>> fail(int status, String message)
    {
        Map<String, String> body = new LinkedHashMap<String, String>();
        body.put("code", "FAIL");
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

    private String header(HttpServletRequest request, String name)
    {
        return request.getHeader(name);
    }

    private WxUserProfile currentUser(HttpServletRequest request)
    {
        return (WxUserProfile) request.getAttribute(WxUserAuthInterceptor.CURRENT_USER);
    }

    public static class JsapiBody
    {
        private String description;

        private Integer amountTotal;

        private String outTradeNo;

        private String attach;

        public String getDescription()
        {
            return description;
        }

        public void setDescription(String description)
        {
            this.description = description;
        }

        public Integer getAmountTotal()
        {
            return amountTotal;
        }

        public void setAmountTotal(Integer amountTotal)
        {
            this.amountTotal = amountTotal;
        }

        public String getOutTradeNo()
        {
            return outTradeNo;
        }

        public void setOutTradeNo(String outTradeNo)
        {
            this.outTradeNo = outTradeNo;
        }

        public String getAttach()
        {
            return attach;
        }

        public void setAttach(String attach)
        {
            this.attach = attach;
        }
    }

    public static class TradeNoBody
    {
        private String outTradeNo;

        public String getOutTradeNo()
        {
            return outTradeNo;
        }

        public void setOutTradeNo(String outTradeNo)
        {
            this.outTradeNo = outTradeNo;
        }
    }
}
