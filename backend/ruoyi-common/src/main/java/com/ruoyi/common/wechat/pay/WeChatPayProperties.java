package com.ruoyi.common.wechat.pay;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import com.ruoyi.common.config.ConfigSecrets;
import com.wechat.pay.java.core.RSAPublicKeyConfig;
import com.wechat.pay.java.core.util.PemUtil;

/**
 * 微信支付配置，对应 ruoyi.wechat.pay。小程序 AppID 复用 ruoyi.wechat.miniapp.appid。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.wechat.pay")
public class WeChatPayProperties
{
    private static final Pattern MCH_ID = Pattern.compile("^[0-9]{8,16}$");

    private static final Pattern SERIAL = Pattern.compile("^[0-9A-Fa-f]{16,64}$");

    /** 关闭时不创建微信支付客户端。 */
    private boolean enabled = false;

    /** 商户号 */
    private String mchId;

    /** 商户 API 证书序列号 */
    private String merchantSerialNumber;

    /** 商户 API 私钥 PEM，可用环境变量中的 \\n 表示换行 */
    private String privateKey;

    /** 微信支付公钥 ID */
    private String publicKeyId;

    /** 微信支付公钥 PEM */
    private String publicKey;

    /** APIv3 密钥，32 字节 */
    private String apiV3Key;

    /** 支付结果回调地址 */
    private String notifyUrl;

    /** 退款结果回调地址 */
    private String refundNotifyUrl;

    /** 订单支付有效分钟数 */
    private int expireMinutes = 120;

    public void validate(String miniappAppid)
    {
        if (!enabled)
        {
            return;
        }
        if (ConfigSecrets.missing(miniappAppid))
        {
            throw new IllegalStateException("微信支付已启用，请配置 ruoyi.wechat.miniapp.appid");
        }
        if (ConfigSecrets.missing(mchId) || !MCH_ID.matcher(mchId.trim()).matches())
        {
            throw new IllegalStateException("微信支付商户号未配置，请检查 ruoyi.wechat.pay.mch-id");
        }
        if (ConfigSecrets.missing(merchantSerialNumber) || !SERIAL.matcher(merchantSerialNumber.trim()).matches())
        {
            throw new IllegalStateException("微信支付商户证书序列号未配置，请检查 ruoyi.wechat.pay.merchant-serial-number");
        }
        if (ConfigSecrets.missing(publicKeyId) || publicKeyId.trim().length() > 128)
        {
            throw new IllegalStateException("微信支付公钥 ID 未配置，请检查 ruoyi.wechat.pay.public-key-id");
        }
        if (ConfigSecrets.missing(apiV3Key) || apiV3Key.trim().getBytes(StandardCharsets.UTF_8).length != 32)
        {
            throw new IllegalStateException("微信支付 APIv3 密钥必须是 32 字节，请检查 ruoyi.wechat.pay.api-v3-key");
        }
        requireHttps(notifyUrl, "ruoyi.wechat.pay.notify-url");
        requireHttps(refundNotifyUrl, "ruoyi.wechat.pay.refund-notify-url");
        if (expireMinutes < 1 || expireMinutes > 10080)
        {
            throw new IllegalStateException("ruoyi.wechat.pay.expire-minutes 必须在 1 到 10080 之间");
        }
        try
        {
            PemUtil.loadPrivateKeyFromString(ConfigSecrets.normalizePem(privateKey));
            PemUtil.loadPublicKeyFromString(ConfigSecrets.normalizePem(publicKey));
        }
        catch (RuntimeException ex)
        {
            throw new IllegalStateException("微信支付私钥或公钥无法解析，请检查 ruoyi.wechat.pay 的 private-key 与 public-key");
        }
    }

    public RSAPublicKeyConfig toConfig()
    {
        return new RSAPublicKeyConfig.Builder()
                .merchantId(mchId.trim())
                .privateKey(ConfigSecrets.normalizePem(privateKey))
                .publicKey(ConfigSecrets.normalizePem(publicKey))
                .publicKeyId(publicKeyId.trim())
                .merchantSerialNumber(merchantSerialNumber.trim())
                .apiV3Key(apiV3Key.trim())
                .build();
    }

    private static void requireHttps(String url, String name)
    {
        if (ConfigSecrets.missing(url) || !url.trim().startsWith("https://") || url.trim().contains("?"))
        {
            throw new IllegalStateException("微信支付回调地址必须是不带参数的 https 地址，请检查 " + name);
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

    public String getMchId()
    {
        return mchId;
    }

    public void setMchId(String mchId)
    {
        this.mchId = mchId;
    }

    public String getMerchantSerialNumber()
    {
        return merchantSerialNumber;
    }

    public void setMerchantSerialNumber(String merchantSerialNumber)
    {
        this.merchantSerialNumber = merchantSerialNumber;
    }

    public String getPrivateKey()
    {
        return privateKey;
    }

    public void setPrivateKey(String privateKey)
    {
        this.privateKey = privateKey;
    }

    public String getPublicKeyId()
    {
        return publicKeyId;
    }

    public void setPublicKeyId(String publicKeyId)
    {
        this.publicKeyId = publicKeyId;
    }

    public String getPublicKey()
    {
        return publicKey;
    }

    public void setPublicKey(String publicKey)
    {
        this.publicKey = publicKey;
    }

    public String getApiV3Key()
    {
        return apiV3Key;
    }

    public void setApiV3Key(String apiV3Key)
    {
        this.apiV3Key = apiV3Key;
    }

    public String getNotifyUrl()
    {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl)
    {
        this.notifyUrl = notifyUrl;
    }

    public String getRefundNotifyUrl()
    {
        return refundNotifyUrl;
    }

    public void setRefundNotifyUrl(String refundNotifyUrl)
    {
        this.refundNotifyUrl = refundNotifyUrl;
    }

    public int getExpireMinutes()
    {
        return expireMinutes;
    }

    public void setExpireMinutes(int expireMinutes)
    {
        this.expireMinutes = expireMinutes;
    }
}
