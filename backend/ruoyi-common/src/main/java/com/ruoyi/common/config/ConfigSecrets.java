package com.ruoyi.common.config;

/**
 * 判断配置值是否仍是仓库占位符。真实密钥只出现在部署环境的配置里。
 *
 * @author ruoyi
 */
public final class ConfigSecrets
{
    private ConfigSecrets()
    {
    }

    public static boolean missing(String value)
    {
        if (value == null)
        {
            return true;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() || trimmed.startsWith("your-");
    }

    /**
     * 把环境变量里的 \n 还原成 PEM 换行。
     */
    public static String normalizePem(String value)
    {
        String pem = value == null ? "" : value.trim();
        if (pem.indexOf("\\n") >= 0)
        {
            pem = pem.replace("\\n", "\n");
        }
        return pem;
    }
}
