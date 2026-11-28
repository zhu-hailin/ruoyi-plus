package com.ruoyi.common.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.oss.OssProperties;
import com.ruoyi.common.sms.AliyunSmsProperties;
import com.ruoyi.common.storage.CosProperties;
import com.ruoyi.common.storage.StorageType;
import com.ruoyi.common.storage.StorageTypeResolver;
import com.ruoyi.common.wechat.WeChatMiniProgramProperties;
import com.ruoyi.common.wechat.WeChatServerProperties;
import com.ruoyi.common.wechat.pay.WeChatPayProperties;

/**
 * 功能打开后，缺配置就拒绝启动。默认关闭的功能不检查占位符。
 *
 * @author ruoyi
 */
@Component
public class IntegrationConfigValidator
{
    @Autowired
    private StorageTypeResolver storageTypeResolver;

    @Autowired
    private OssProperties ossProperties;

    @Autowired
    private CosProperties cosProperties;

    @Autowired
    private WeChatPayProperties payProperties;

    @Autowired
    private WeChatMiniProgramProperties miniappProperties;

    @Autowired
    private WeChatServerProperties serverProperties;

    @Autowired
    private AliyunSmsProperties smsProperties;

    @PostConstruct
    public void validate()
    {
        StorageType type = storageTypeResolver.resolve();
        if (type == StorageType.ALIYUN)
        {
            ossProperties.requireComplete();
        }
        if (type == StorageType.TENCENT)
        {
            cosProperties.requireComplete();
        }
        if (payProperties.isEnabled())
        {
            payProperties.validate(miniappProperties.getAppid());
        }
        if (serverProperties.isEnabled())
        {
            serverProperties.validate(miniappProperties.getAppid(), miniappProperties.getSecret());
        }
        if (smsProperties.isEnabled())
        {
            smsProperties.validate();
        }
    }
}
