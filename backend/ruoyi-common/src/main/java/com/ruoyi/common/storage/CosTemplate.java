package com.ruoyi.common.storage;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.model.ObjectMetadata;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.file.FileSizeLimitExceededException;
import com.ruoyi.common.exception.file.InvalidExtensionException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.uuid.IdUtils;

/**
 * 腾讯云 COS 上传、删除和访问地址。
 *
 * @author ruoyi
 */
public class CosTemplate
{
    private static final Logger log = LoggerFactory.getLogger(CosTemplate.class);

    private final COSClient cosClient;

    private final CosProperties properties;

    public CosTemplate(COSClient cosClient, CosProperties properties)
    {
        this.cosClient = cosClient;
        this.properties = properties;
    }

    /**
     * 上传到配置的目录，返回可访问地址。
     */
    public String upload(MultipartFile file, String[] allowedExtension)
            throws InvalidExtensionException, FileSizeLimitExceededException
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("上传文件不能为空");
        }
        FileUploadUtils.assertAllowed(file, allowedExtension);
        String objectKey = joinKey(properties.getDir(), StringUtils.format("{}/{}.{}", DateUtils.datePath(),
                IdUtils.fastSimpleUUID(), FileUploadUtils.getExtension(file)));
        try (InputStream inputStream = file.getInputStream())
        {
            ObjectMetadata metadata = new ObjectMetadata();
            if (StringUtils.isNotEmpty(file.getContentType()))
            {
                metadata.setContentType(file.getContentType());
            }
            metadata.setContentLength(file.getSize());
            cosClient.putObject(properties.getBucketName(), objectKey, inputStream, metadata);
            return getUrl(objectKey);
        }
        catch (IOException | CosClientException e)
        {
            log.error("COS文件上传失败，objectKey: {}", objectKey);
            throw new ServiceException("COS文件上传失败");
        }
    }

    /**
     * 按对象名或访问地址删除文件。
     */
    public void delete(String objectKeyOrUrl)
    {
        String key = objectKeyOrUrl.startsWith("http://") || objectKeyOrUrl.startsWith("https://")
                ? getObjectKey(objectKeyOrUrl) : normalizeKey(objectKeyOrUrl);
        try
        {
            cosClient.deleteObject(properties.getBucketName(), key);
        }
        catch (CosClientException e)
        {
            log.error("COS文件删除失败，objectKey: {}", key);
            throw new ServiceException("COS文件删除失败");
        }
    }

    /**
     * 拼接访问地址。自定义域名优先，否则使用 https://{bucket}.cos.{region}.myqcloud.com。
     */
    public String getUrl(String objectKey)
    {
        return StringUtils.removeEnd(resolveDomain(), "/") + "/" + normalizeKey(objectKey);
    }

    /**
     * 从访问地址还原对象名。
     */
    public String getObjectKey(String url)
    {
        if (StringUtils.isEmpty(url))
        {
            throw new ServiceException("COS文件地址不能为空");
        }
        String key = url;
        String domain = StringUtils.removeEnd(resolveDomain(), "/");
        if (url.startsWith(domain))
        {
            key = url.substring(domain.length());
        }
        else if (url.startsWith("http://") || url.startsWith("https://"))
        {
            try
            {
                key = URI.create(url).getPath();
            }
            catch (IllegalArgumentException e)
            {
                throw new ServiceException("非法的COS文件地址");
            }
        }
        int queryIndex = key.indexOf('?');
        if (queryIndex >= 0)
        {
            key = key.substring(0, queryIndex);
        }
        return normalizeKey(key);
    }

    /**
     * 生成临时访问地址。
     */
    public String generatePresignedUrl(String objectKey, long expireSeconds)
    {
        if (expireSeconds <= 0)
        {
            throw new ServiceException("预签名有效期必须大于0");
        }
        String key = normalizeKey(objectKey);
        try
        {
            Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000L);
            return cosClient.generatePresignedUrl(properties.getBucketName(), key, expiration).toString();
        }
        catch (CosClientException e)
        {
            log.error("COS预签名地址生成失败，objectKey: {}", key);
            throw new ServiceException("COS预签名地址生成失败");
        }
    }

    private String resolveDomain()
    {
        if (StringUtils.isNotEmpty(properties.getDomain()))
        {
            return properties.getDomain();
        }
        if (StringUtils.isEmpty(properties.getBucketName()) || StringUtils.isEmpty(properties.getRegion()))
        {
            throw new ServiceException("COS存储桶和地域不能为空");
        }
        return "https://" + properties.getBucketName() + ".cos." + properties.getRegion().trim() + ".myqcloud.com";
    }

    private String normalizeKey(String objectKey)
    {
        if (StringUtils.isEmpty(objectKey))
        {
            throw new ServiceException("COS对象名不能为空");
        }
        return StringUtils.stripStart(objectKey, "/");
    }

    private String joinKey(String dir, String name)
    {
        String normalizedDir = StringUtils.strip(dir, "/");
        return StringUtils.isEmpty(normalizedDir) ? name : normalizedDir + "/" + name;
    }
}
