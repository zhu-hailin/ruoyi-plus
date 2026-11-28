package com.ruoyi.common.oss;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * 启用 OSS 时创建客户端。配置不完整则启动失败，避免上传时才发现。
 *
 * @author ruoyi
 */
@Configuration
@ConditionalOnProperty(prefix = "ruoyi.oss", name = "enabled", havingValue = "true")
public class OssConfiguration
{
    @Bean(destroyMethod = "shutdown")
    public OSS ossClient(OssProperties properties)
    {
        if (StringUtils.isEmpty(properties.getEndpoint()) || StringUtils.isEmpty(properties.getRegion())
                || StringUtils.isEmpty(properties.getAccessKeyId()) || StringUtils.isEmpty(properties.getAccessKeySecret())
                || StringUtils.isEmpty(properties.getBucketName()))
        {
            throw new ServiceException("OSS配置不完整，请检查 ruoyi.oss 的 endpoint、region、密钥和 bucket");
        }
        return OSSClientBuilder.create()
                .endpoint(properties.getEndpoint())
                .region(properties.getRegion())
                .credentialsProvider(new DefaultCredentialProvider(properties.getAccessKeyId(), properties.getAccessKeySecret()))
                .build();
    }

    @Bean
    public OssTemplate ossTemplate(OSS ossClient, OssProperties properties)
    {
        return new OssTemplate(ossClient, properties);
    }
}
