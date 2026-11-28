package com.ruoyi.common.sms;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import com.ruoyi.common.config.ConfigSecrets;
import com.ruoyi.common.exception.ServiceException;

/**
 * 阿里云短信配置，对应 ruoyi.sms.aliyun。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.sms.aliyun")
public class AliyunSmsProperties
{
    private boolean enabled = false;

    private String accessKeyId;

    private String accessKeySecret;

    /** 短信服务地址，官方公共地址为 dysmsapi.aliyuncs.com */
    private String endpoint;

    /** 已审核通过的短信签名 */
    private String signName;

    /** 业务自定义的模板键到模板 CODE */
    private Map<String, String> templates = new LinkedHashMap<String, String>();

    public void validate()
    {
        if (!enabled)
        {
            return;
        }
        if (ConfigSecrets.missing(accessKeyId) || ConfigSecrets.missing(accessKeySecret) || ConfigSecrets.missing(endpoint)
                || ConfigSecrets.missing(signName))
        {
            throw new IllegalStateException("短信配置不完整，请检查 ruoyi.sms.aliyun 的密钥、endpoint 和 sign-name");
        }
    }

    public String requireTemplate(String templateKey)
    {
        String templateCode = templates == null ? null : templates.get(templateKey);
        if (ConfigSecrets.missing(templateCode))
        {
            throw new ServiceException("短信模板未配置：" + templateKey);
        }
        return templateCode.trim();
    }

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getAccessKeyId()
    {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId)
    {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret()
    {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret)
    {
        this.accessKeySecret = accessKeySecret;
    }

    public String getEndpoint()
    {
        return endpoint;
    }

    public void setEndpoint(String endpoint)
    {
        this.endpoint = endpoint;
    }

    public String getSignName()
    {
        return signName;
    }

    public void setSignName(String signName)
    {
        this.signName = signName;
    }

    public Map<String, String> getTemplates()
    {
        return templates;
    }

    public void setTemplates(Map<String, String> templates)
    {
        this.templates = templates;
    }
}
