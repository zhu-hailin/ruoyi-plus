package com.ruoyi.common.wechat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 用手机号快速验证组件返回的 code 换取手机号。
 *
 * @author ruoyi
 */
@Component
public class WeChatPhoneNumberService
{
    private static final Logger log = LoggerFactory.getLogger(WeChatPhoneNumberService.class);

    private static final String PHONE_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber";

    @Autowired
    private WeChatAccessTokenService accessTokenService;

    @Autowired
    private WeChatApiClient apiClient;

    @Autowired
    private WeChatMiniProgramProperties miniappProperties;

    /**
     * @param openid 当前登录用户的 openid。传入后微信会校验 code 与该用户是否匹配
     */
    public WxPhoneNumber getPhoneNumber(String code, String openid)
    {
        if (StringUtils.isEmpty(code) || code.length() > 256)
        {
            throw new ServiceException("请提供有效的手机号凭证");
        }
        String token = accessTokenService.getAccessToken();
        String url = UriComponentsBuilder.fromUriString(PHONE_URL).queryParam("access_token", token).build().encode().toUriString();
        JSONObject request = new JSONObject();
        request.put("code", code);
        if (StringUtils.isNotEmpty(openid))
        {
            request.put("openid", openid);
        }
        JSONObject json = JSON.parseObject(apiClient.postJson("getuserphonenumber", url, request));
        if (json == null)
        {
            throw new ServiceException("微信手机号响应为空");
        }
        Integer errcode = json.getInteger("errcode");
        if (errcode != null && errcode.intValue() != 0)
        {
            log.warn("获取微信手机号失败，errcode: {}", errcode);
            throw new ServiceException("获取微信手机号失败");
        }
        JSONObject info = json.getJSONObject("phone_info");
        if (info == null || StringUtils.isEmpty(info.getString("purePhoneNumber")))
        {
            throw new ServiceException("微信手机号响应不完整");
        }
        JSONObject watermark = info.getJSONObject("watermark");
        if (watermark != null && StringUtils.isNotEmpty(watermark.getString("appid"))
                && !miniappProperties.getAppid().trim().equals(watermark.getString("appid")))
        {
            log.warn("微信手机号水印 appid 与当前小程序不一致");
            throw new ServiceException("微信手机号校验失败");
        }
        WxPhoneNumber phone = new WxPhoneNumber();
        phone.setPhoneNumber(info.getString("phoneNumber"));
        phone.setPurePhoneNumber(info.getString("purePhoneNumber"));
        phone.setCountryCode(info.getString("countryCode"));
        return phone;
    }
}
