package com.ruoyi.common.oss;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import com.ruoyi.common.config.ConfigSecrets;

/**
 * 阿里云 OSS 配置，对应 ruoyi.oss。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.oss")
public class OssProperties
{
    /** 是否启用 OSS。关闭时上传仍走本地目录。 */
    private boolean enabled = false;

    /** 服务地址，例如 https://oss-cn-hangzhou.aliyuncs.com */
    private String endpoint;

    /** 地域，例如 cn-hangzhou */
    private String region;

    /** AccessKey ID */
    private String accessKeyId;

    /** AccessKey Secret */
    private String accessKeySecret;

    /** Bucket 名称 */
    private String bucketName;

    /** 自定义访问域名，为空时按 bucket 和 endpoint 拼接 */
    private String domain;

    /** 对象目录前缀 */
    private String dir = "";

    /**
     * 启用阿里云时，占位符和空值都视为未配置。
     */
    public void requireComplete()
    {
        if (ConfigSecrets.missing(endpoint) || ConfigSecrets.missing(region) || ConfigSecrets.missing(accessKeyId)
                || ConfigSecrets.missing(accessKeySecret) || ConfigSecrets.missing(bucketName))
        {
            throw new IllegalStateException("OSS配置不完整，请检查 ruoyi.oss 的 endpoint、region、密钥和 bucket");
        }
    }

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getEndpoint()
    {
        return endpoint;
    }

    public void setEndpoint(String endpoint)
    {
        this.endpoint = endpoint;
    }

    public String getRegion()
    {
        return region;
    }

    public void setRegion(String region)
    {
        this.region = region;
    }

    public String getAccessKeyId()
    {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId)
    {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret()
    {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret)
    {
        this.accessKeySecret = accessKeySecret;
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
