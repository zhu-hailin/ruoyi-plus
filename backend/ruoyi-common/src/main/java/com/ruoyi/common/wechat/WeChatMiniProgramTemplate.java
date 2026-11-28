package com.ruoyi.common.wechat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 调用微信小程序登录凭证校验接口。
 *
 * @author ruoyi
 */
@Component
public class WeChatMiniProgramTemplate
{
    private static final Logger log = LoggerFactory.getLogger(WeChatMiniProgramTemplate.class);

    private static final String JSCODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    private final RestClient restClient;

    private final WeChatMiniProgramProperties properties;

    @Autowired
    public WeChatMiniProgramTemplate(WeChatMiniProgramProperties properties)
    {
        this(RestClient.create(), properties);
    }

    public WeChatMiniProgramTemplate(RestClient restClient, WeChatMiniProgramProperties properties)
    {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * 用 wx.login 拿到的 code 换取 openid。不记录含密钥的请求地址。
     */
    public WeChatSession code2Session(String code)
    {
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException("请提供有效的微信登录凭证");
        }
        if (StringUtils.isEmpty(properties.getAppid()) || StringUtils.isEmpty(properties.getSecret()))
        {
            throw new ServiceException("微信小程序配置不完整，请检查 ruoyi.wechat.miniapp");
        }

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(JSCODE2SESSION_URL)
                .queryParam("appid", properties.getAppid())
                .queryParam("secret", properties.getSecret())
                .queryParam("js_code", code)
                .queryParam("grant_type", "authorization_code");

        String body;
        try
        {
            log.debug("请求微信登录凭证校验");
            body = restClient.get().uri(builder.build().toUri()).retrieve().body(String.class);
        }
        catch (RestClientException e)
        {
            log.error("微信登录接口请求失败，异常类型: {}", e.getClass().getSimpleName());
            throw new ServiceException("微信登录服务暂不可用，请稍后重试");
        }
        WeChatSession session;
        try
        {
            session = JSON.parseObject(body, WeChatSession.class);
        }
        catch (JSONException e)
        {
            log.warn("微信登录接口响应解析失败");
            throw new ServiceException("微信登录接口响应解析失败");
        }
        if (session == null)
        {
            throw new ServiceException("微信登录接口响应为空");
        }
        if (!session.isSuccess())
        {
            log.warn("微信登录失败，errcode: {}", session.getErrcode());
        }
        return session;
    }
}
