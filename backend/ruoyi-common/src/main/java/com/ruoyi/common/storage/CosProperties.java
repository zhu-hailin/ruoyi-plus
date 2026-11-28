package com.ruoyi.common.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import com.ruoyi.common.config.ConfigSecrets;

/**
 * 腾讯云 COS 配置，对应 ruoyi.cos。是否启用由 ruoyi.storage.type 决定。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.cos")
public class CosProperties
{
    /** SecretId */
    private String secretId;

    /** SecretKey */
    private String secretKey;

    /** 地域，例如 ap-guangzhou */
    private String region;

    /** 存储桶名称，通常带 APPID 后缀 */
    private String bucketName;

    /** 自定义访问域名，为空时按 bucket 和 region 拼接 */
    private String domain;

    /** 对象目录前缀 */
    private String dir = "";

    public void requireComplete()
    {
        if (ConfigSecrets.missing(secretId) || ConfigSecrets.missing(secretKey) || ConfigSecrets.missing(region)
                || ConfigSecrets.missing(bucketName))
        {
            throw new IllegalStateException("COS配置不完整，请检查 ruoyi.cos 的密钥、region 和 bucket");
        }
    }

    public String getSecretId()
    {
        return secretId;
    }

    public void setSecretId(String secretId)
    {
        this.secretId = secretId;
    }

    public String getSecretKey()
    {
        return secretKey;
    }

    public void setSecretKey(String secretKey)
    {
        this.secretKey = secretKey;
    }

    public String getRegion()
    {
        return region;
    }

    public void setRegion(String region)
    {
        this.region = region;
    }

    public String getBucketName()
    {
        return bucketName;
    }

    public void setBucketName(String bucketName)
    {
        this.bucketName = bucketName;
    }

    public String getDomain()
    {
        return domain;
    }

    public void setDomain(String domain)
    {
        this.domain = domain;
    }

    public String getDir()
    {
        return dir;
    }

    public void setDir(String dir)
    {
        this.dir = dir;
    }
}
