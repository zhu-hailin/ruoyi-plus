package com.ruoyi.common.wechat;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import com.ruoyi.common.config.ConfigSecrets;
import com.ruoyi.common.exception.ServiceException;

/**
 * 小程序服务端能力配置，对应 ruoyi.wechat.server。凭证复用 ruoyi.wechat.miniapp。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.wechat.server")
public class WeChatServerProperties
{
    private static final Set<String> STATES = Set.of("formal", "developer", "trial");

    private static final Set<String> LANGS = Set.of("zh_CN", "en_US", "zh_HK", "zh_TW");

    /** 关闭时不请求微信，也不校验小程序密钥。 */
    private boolean enabled = false;

    /** access_token 提前刷新的秒数。稳定版凭据会提前 5 分钟更新。 */
    private int tokenRefreshMarginSeconds = 300;

    /** 订阅消息跳转的小程序版本。 */
    private String miniprogramState = "formal";

    /** 订阅消息语言。 */
    private String lang = "zh_CN";

    /** 业务自定义的模板键到模板 ID。 */
    private Map<String, String> templates = new LinkedHashMap<String, String>();

    public void validate(String appid, String secret)
    {
        if (!enabled)
        {
            return;
        }
        if (ConfigSecrets.missing(appid) || ConfigSecrets.missing(secret))
        {
            throw new IllegalStateException("微信服务端能力已启用，请配置 ruoyi.wechat.miniapp 的 appid 和 secret");
        }
        if (tokenRefreshMarginSeconds < 0 || tokenRefreshMarginSeconds > 7000)
        {
            throw new IllegalStateException("ruoyi.wechat.server.token-refresh-margin-seconds 必须在 0 到 7000 之间");
        }
        if (!STATES.contains(miniprogramState))
        {
            throw new IllegalStateException("ruoyi.wechat.server.miniprogram-state 只支持 formal、developer、trial");
        }
        if (!LANGS.contains(lang))
        {
            throw new IllegalStateException("ruoyi.wechat.server.lang 只支持 zh_CN、en_US、zh_HK、zh_TW");
        }
    }

    public String requireTemplate(String templateKey)
    {
        String templateId = templates == null ? null : templates.get(templateKey);
        if (ConfigSecrets.missing(templateId))
        {
            throw new ServiceException("订阅消息模板未配置：" + templateKey);
        }
        return templateId.trim();
    }

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public int getTokenRefreshMarginSeconds()
    {
        return tokenRefreshMarginSeconds;
    }

    public void setTokenRefreshMarginSeconds(int tokenRefreshMarginSeconds)
    {
        this.tokenRefreshMarginSeconds = tokenRefreshMarginSeconds;
    }

    public String getMiniprogramState()
    {
        return miniprogramState;
    }

    public void setMiniprogramState(String miniprogramState)
    {
        this.miniprogramState = miniprogramState;
    }

    public String getLang()
    {
        return lang;
    }

    public void setLang(String lang)
    {
        this.lang = lang;
    }

    public Map<String, String> getTemplates()
    {
        return templates;
    }

    public void setTemplates(Map<String, String> templates)
    {
        this.templates = templates;
    }
}
