package com.ruoyi.common.storage;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * 生效类型为阿里云时才创建 OSS 客户端。
 *
 * @author ruoyi
 */
public class OnAliyunStorageCondition implements Condition
{
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata)
    {
        try
        {
            String type = context.getEnvironment().getProperty("ruoyi.storage.type");
            boolean ossEnabled = Boolean.parseBoolean(context.getEnvironment().getProperty("ruoyi.oss.enabled", "false"));
            return StorageTypeResolver.resolve(type, ossEnabled) == StorageType.ALIYUN;
        }
        catch (IllegalStateException ex)
        {
            return false;
        }
    }
}
