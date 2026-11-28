package com.ruoyi.common.storage;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * 生效类型为腾讯云时才创建 COS 客户端。
 *
 * @author ruoyi
 */
public class OnTencentStorageCondition implements Condition
{
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata)
    {
        try
        {
            String type = context.getEnvironment().getProperty("ruoyi.storage.type");
            boolean ossEnabled = Boolean.parseBoolean(context.getEnvironment().getProperty("ruoyi.oss.enabled", "false"));
            return StorageTypeResolver.resolve(type, ossEnabled) == StorageType.TENCENT;
        }
        catch (IllegalStateException ex)
        {
            return false;
        }
    }
}
