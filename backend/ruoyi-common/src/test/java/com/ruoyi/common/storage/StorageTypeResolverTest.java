package com.ruoyi.common.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class StorageTypeResolverTest
{
    @Test
    void ossEnabledKeepsAliyunWhenTypeStaysLocal()
    {
        assertEquals(StorageType.LOCAL, StorageTypeResolver.resolve("local", false));
        assertEquals(StorageType.LOCAL, StorageTypeResolver.resolve(null, false));
        assertEquals(StorageType.ALIYUN, StorageTypeResolver.resolve("local", true));
        assertEquals(StorageType.ALIYUN, StorageTypeResolver.resolve("aliyun", false));
    }

    @Test
    void tencentIsExclusiveWithOss()
    {
        assertEquals(StorageType.TENCENT, StorageTypeResolver.resolve(" tencent ", false));
        assertThrows(IllegalStateException.class, () -> StorageTypeResolver.resolve("tencent", true));
        assertThrows(IllegalStateException.class, () -> StorageTypeResolver.resolve("s3", false));
    }
}
