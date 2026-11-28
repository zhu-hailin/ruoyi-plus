package com.ruoyi.common.sms;

import java.util.Map;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.ruoyi.common.config.ConfigSecrets;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 阿里云短信发送。签名使用配置中的 sign-name，不在代码里写死。
 *
 * @author ruoyi
 */
@Component
public class AliyunSmsTemplate
{
    private static final Logger log = LoggerFactory.getLogger(AliyunSmsTemplate.class);

    @Autowired
    private AliyunSmsProperties properties;

    private Client client;

    @PostConstruct
    public void init()
    {
        if (!properties.isEnabled())
        {
            return;
        }
        properties.validate();
        try
        {
            Config config = new Config()
                    .setAccessKeyId(properties.getAccessKeyId().trim())
                    .setAccessKeySecret(properties.getAccessKeySecret().trim());
            config.endpoint = properties.getEndpoint().trim();
            client = new Client(config);
        }
        catch (Exception e)
        {
            throw new IllegalStateException("阿里云短信客户端初始化失败，请检查 ruoyi.sms.aliyun");
        }
    }

    /**
     * 按配置里的模板键发送。
     */
    public String sendByTemplateKey(String phoneNumbers, String templateKey, Map<String, String> templateParam)
    {
        return send(phoneNumbers, properties.requireTemplate(templateKey), templateParam);
    }

    /**
     * templateCode 应来自配置。返回阿里云 BizId。
     */
    public String send(String phoneNumbers, String templateCode, Map<String, String> templateParam)
    {
        if (!properties.isEnabled() || client == null)
        {
            throw new ServiceException("阿里云短信未启用");
        }
        if (StringUtils.isEmpty(phoneNumbers) || phoneNumbers.length() > 1024)
        {
            throw new ServiceException("短信接收号码无效");
        }
        if (ConfigSecrets.missing(templateCode))
        {
            throw new ServiceException("短信模板未配置");
        }
        SendSmsRequest request = new SendSmsRequest()
                .setPhoneNumbers(phoneNumbers.trim())
                .setSignName(properties.getSignName().trim())
                .setTemplateCode(templateCode.trim());
        if (templateParam != null && !templateParam.isEmpty())
        {
            request.setTemplateParam(JSON.toJSONString(templateParam));
        }
        try
        {
            SendSmsResponse response = client.sendSms(request);
            String code = response.getBody() == null ? null : response.getBody().getCode();
            if (!"OK".equals(code))
            {
                log.warn("短信发送失败，code: {}", code);
                throw new ServiceException("短信发送失败");
            }
            return response.getBody().getBizId();
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            log.error("短信发送请求失败，异常类型: {}", e.getClass().getSimpleName());
            throw new ServiceException("短信发送失败");
        }
    }
}
