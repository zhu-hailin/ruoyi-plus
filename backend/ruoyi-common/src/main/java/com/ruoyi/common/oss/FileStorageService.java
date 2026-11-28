package com.ruoyi.common.oss;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.storage.CosTemplate;
import com.ruoyi.common.storage.StorageType;
import com.ruoyi.common.storage.StorageTypeResolver;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;

/**
 * 文件保存入口。按 ruoyi.storage.type 选择本地、阿里云 OSS 或腾讯云 COS，同一时刻只写一个提供方。
 *
 * @author ruoyi
 */
@Component
public class FileStorageService
{
    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    @Autowired
    private StorageTypeResolver storageTypeResolver;

    @Autowired
    private ObjectProvider<OssTemplate> ossTemplateProvider;

    @Autowired
    private ObjectProvider<CosTemplate> cosTemplateProvider;

    /**
     * @return 云端访问地址，或本地 /profile 相对路径
     */
    public String upload(String baseDir, MultipartFile file, String[] allowedExtension, boolean useCustomNaming) throws Exception
    {
        StorageType type = storageTypeResolver.resolve();
        if (type == StorageType.ALIYUN)
        {
            return ossTemplateProvider.getObject().upload(file, allowedExtension);
        }
        if (type == StorageType.TENCENT)
        {
            return cosTemplateProvider.getObject().upload(file, allowedExtension);
        }
        return FileUploadUtils.upload(baseDir, file, allowedExtension, useCustomNaming);
    }

    /**
     * 按上传时保存的地址删除文件。远程地址与当前提供方不一致时无法删除，只记录日志。
     */
    public void delete(String stored)
    {
        if (StringUtils.isEmpty(stored))
        {
            return;
        }
        if (stored.startsWith(Constants.HTTP) || stored.startsWith(Constants.HTTPS))
        {
            StorageType type = storageTypeResolver.resolve();
            if (type == StorageType.ALIYUN)
            {
                ossTemplateProvider.getObject().delete(stored);
                return;
            }
            if (type == StorageType.TENCENT)
            {
                cosTemplateProvider.getObject().delete(stored);
                return;
            }
            log.warn("当前为本地存储，无法删除远程文件");
            return;
        }
        if (FileUtils.checkAllowDownload(stored))
        {
            FileUtils.deleteFile(RuoYiConfig.getProfile() + FileUtils.stripPrefix(stored));
        }
    }
}
