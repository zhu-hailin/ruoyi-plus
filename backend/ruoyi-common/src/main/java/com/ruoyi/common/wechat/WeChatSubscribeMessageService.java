package com.ruoyi.common.wechat;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.config.ConfigSecrets;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 发送小程序订阅消息。模板 ID 从 ruoyi.wechat.server.templates 读取。
 *
 * @author ruoyi
 */
@Component
public class WeChatSubscribeMessageService
{
    private static final Logger log = LoggerFactory.getLogger(WeChatSubscribeMessageService.class);

    private static final String SEND_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send";

    @Autowired
    private WeChatServerProperties serverProperties;

    @Autowired
    private WeChatAccessTokenService accessTokenService;

    @Autowired
    private WeChatApiClient apiClient;

    /**
     * 按配置里的模板键发送。data 的键是模板字段名，值是展示内容。
     */
    public void sendByTemplateKey(String openid, String templateKey, String page, Map<String, String> data)
    {
        send(openid, serverProperties.requireTemplate(templateKey), page, data);
    }

    /**
     * templateId 仍应来自配置，这里拒绝占位符。
     */
    public void send(String openid, String templateId, String page, Map<String, String> data)
    {
        if (StringUtils.isEmpty(openid) || openid.length() > 64)
        {
            throw new ServiceException("订阅消息接收者无效");
        }
        if (ConfigSecrets.missing(templateId))
        {
            throw new ServiceException("订阅消息模板未配置");
        }
        if (data == null || data.isEmpty())
        {
            throw new ServiceException("订阅消息内容不能为空");
        }
        String token = accessTokenService.getAccessToken();
        String url = UriComponentsBuilder.fromUriString(SEND_URL).queryParam("access_token", token).build().encode().toUriString();
        JSONObject request = new JSONObject();
        request.put("touser", openid);
        request.put("template_id", templateId.trim());
        if (StringUtils.isNotEmpty(page))
        {
            request.put("page", page);
        }
        request.put("miniprogram_state", serverProperties.getMiniprogramState());
        request.put("lang", serverProperties.getLang());
        request.put("data", toData(data));
        JSONObject json = JSON.parseObject(apiClient.postJson("subscribe.send", url, request));
        if (json == null)
        {
            throw new ServiceException("订阅消息响应为空");
        }
        Integer errcode = json.getInteger("errcode");
        if (errcode != null && errcode.intValue() != 0)
        {
            log.warn("订阅消息发送失败，errcode: {}", errcode);
            throw new ServiceException("订阅消息发送失败，errcode: " + errcode);
        }
    }

    private Map<String, Map<String, String>> toData(Map<String, String> data)
    {
        Map<String, Map<String, String>> payload = new LinkedHashMap<String, Map<String, String>>();
        for (Map.Entry<String, String> entry : data.entrySet())
        {
            if (StringUtils.isEmpty(entry.getKey()) || entry.getValue() == null)
            {
                throw new ServiceException("订阅消息字段不能为空");
            }
            Map<String, String> item = new LinkedHashMap<String, String>();
            item.put("value", entry.getValue());
            payload.put(entry.getKey(), item);
        }
        return payload;
    }
}
