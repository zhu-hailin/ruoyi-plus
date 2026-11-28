package com.ruoyi.common.oss;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;

/**
 * 文件保存入口。OSS 开启时上传到阿里云，否则沿用若依本地目录。
 *
 * @author ruoyi
 */
@Component
public class FileStorageService
{
    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    @Autowired
    private OssProperties ossProperties;

    @Autowired
    private ObjectProvider<OssTemplate> ossTemplateProvider;

    /**
     * @return OSS 访问地址，或本地 /profile 相对路径
     */
    public String upload(String baseDir, MultipartFile file, String[] allowedExtension, boolean useCustomNaming) throws Exception
    {
        if (ossProperties.isEnabled())
        {
            return ossTemplateProvider.getObject().upload(file, allowedExtension);
        }
        return FileUploadUtils.upload(baseDir, file, allowedExtension, useCustomNaming);
    }

    /**
     * 按上传时保存的地址删除文件。远程地址在 OSS 关闭时无法删除，只记录日志。
     */
    public void delete(String stored)
    {
        if (StringUtils.isEmpty(stored))
        {
            return;
        }
        if (stored.startsWith(Constants.HTTP) || stored.startsWith(Constants.HTTPS))
        {
            if (!ossProperties.isEnabled())
            {
                log.warn("OSS未启用，无法删除远程文件");
                return;
            }
            ossTemplateProvider.getObject().delete(stored);
            return;
        }
        if (FileUtils.checkAllowDownload(stored))
        {
            FileUtils.deleteFile(RuoYiConfig.getProfile() + FileUtils.stripPrefix(stored));
        }
    }
}
