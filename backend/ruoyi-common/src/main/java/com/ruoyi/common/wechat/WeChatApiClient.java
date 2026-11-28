package com.ruoyi.common.wechat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.ruoyi.common.exception.ServiceException;

/**
 * 调用微信小程序服务端 HTTPS 接口。地址里可能带 access_token，日志只记接口名称。
 *
 * @author ruoyi
 */
@Component
public class WeChatApiClient
{
    private static final Logger log = LoggerFactory.getLogger(WeChatApiClient.class);

    private final RestClient restClient;

    @Autowired
    public WeChatApiClient()
    {
        this(RestClient.create());
    }

    public WeChatApiClient(RestClient restClient)
    {
        this.restClient = restClient;
    }

    public String postJson(String description, String url, Object body)
    {
        try
        {
            log.debug("请求微信接口: {}", description);
            return restClient.post().uri(url).contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(String.class);
        }
        catch (RestClientException e)
        {
            log.error("微信接口请求失败: {}，异常类型: {}", description, e.getClass().getSimpleName());
            throw new ServiceException("微信服务暂不可用，请稍后重试");
        }
    }
}
