package com.ruoyi.common.oss;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.ruoyi.common.storage.OnAliyunStorageCondition;

/**
 * 启用 OSS 时创建客户端。配置不完整则启动失败，避免上传时才发现。
 *
 * @author ruoyi
 */
@Configuration
public class OssConfiguration
{
    @Bean(destroyMethod = "shutdown")
    @Conditional(OnAliyunStorageCondition.class)
    public OSS ossClient(OssProperties properties)
    {
        properties.requireComplete();
        return OSSClientBuilder.create()
                .endpoint(properties.getEndpoint())
                .region(properties.getRegion())
                .credentialsProvider(new DefaultCredentialProvider(properties.getAccessKeyId(), properties.getAccessKeySecret()))
                .build();
    }

    @Bean
    @Conditional(OnAliyunStorageCondition.class)
    public OssTemplate ossTemplate(OSS ossClient, OssProperties properties)
    {
        return new OssTemplate(ossClient, properties);
    }
}
