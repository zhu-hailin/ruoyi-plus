package com.ruoyi.common.storage;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.region.Region;

/**
 * 存储类型为 tencent 时创建 COS 客户端。配置不完整则启动失败。
 *
 * @author ruoyi
 */
@Configuration
public class CosConfiguration
{
    @Bean(destroyMethod = "shutdown")
    @Conditional(OnTencentStorageCondition.class)
    public COSClient cosClient(CosProperties properties)
    {
        properties.requireComplete();
        BasicCOSCredentials credentials = new BasicCOSCredentials(properties.getSecretId().trim(), properties.getSecretKey().trim());
        ClientConfig clientConfig = new ClientConfig(new Region(properties.getRegion().trim()));
        return new COSClient(credentials, clientConfig);
    }

    @Bean
    @Conditional(OnTencentStorageCondition.class)
    public CosTemplate cosTemplate(COSClient cosClient, CosProperties properties)
    {
        return new CosTemplate(cosClient, properties);
    }
}
