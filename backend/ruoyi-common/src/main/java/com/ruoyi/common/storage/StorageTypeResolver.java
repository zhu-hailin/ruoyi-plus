package com.ruoyi.common.storage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.oss.OssProperties;
import com.ruoyi.common.utils.StringUtils;

/**
 * 解析唯一的存储提供方。oss.enabled=true 且类型仍是 local 时继续走阿里云，保持原有行为。
 *
 * @author ruoyi
 */
@Component
public class StorageTypeResolver
{
    @Autowired
    private StorageProperties storageProperties;

    @Autowired
    private OssProperties ossProperties;

    public StorageType resolve()
    {
        return resolve(storageProperties.getType(), ossProperties.isEnabled());
    }

    public static StorageType resolve(String type, boolean ossEnabled)
    {
        String normalized = StringUtils.isEmpty(type) ? "local" : type.trim().toLowerCase();
        StorageType configured;
        if ("local".equals(normalized))
        {
            configured = StorageType.LOCAL;
        }
        else if ("aliyun".equals(normalized))
        {
            configured = StorageType.ALIYUN;
        }
        else if ("tencent".equals(normalized))
        {
            configured = StorageType.TENCENT;
        }
        else
        {
            throw new IllegalStateException("ruoyi.storage.type 只支持 local、aliyun、tencent");
        }
        if (configured == StorageType.TENCENT && ossEnabled)
        {
            throw new IllegalStateException("存储提供方互斥：ruoyi.storage.type=tencent 时不能同时开启 ruoyi.oss.enabled");
        }
        if (configured == StorageType.LOCAL && ossEnabled)
        {
            return StorageType.ALIYUN;
        }
        return configured;
    }
}
