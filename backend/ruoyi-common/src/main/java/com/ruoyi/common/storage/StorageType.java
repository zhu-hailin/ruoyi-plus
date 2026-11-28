package com.ruoyi.common.storage;

/**
 * 当前生效的文件存储。同一时刻只有一个提供方写文件。
 *
 * @author ruoyi
 */
public enum StorageType
{
    LOCAL,
    ALIYUN,
    TENCENT
}
