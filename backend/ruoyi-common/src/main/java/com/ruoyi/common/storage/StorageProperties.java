package com.ruoyi.common.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件存储类型，对应 ruoyi.storage。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.storage")
public class StorageProperties
{
    /** local、aliyun 或 tencent。默认本地。 */
    private String type = "local";

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }
}
