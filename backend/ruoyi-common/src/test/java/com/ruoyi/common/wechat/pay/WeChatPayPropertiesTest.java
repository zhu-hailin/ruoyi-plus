package com.ruoyi.common.wechat.pay;

import static org.junit.jupiter.api.Assertions.assertThrows;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import com.ruoyi.common.config.ConfigSecrets;

class WeChatPayPropertiesTest
{
    @Test
    void disabledConfigDoesNotRequireSecrets()
    {
        new WeChatPayProperties().validate("your-miniapp-appid");
    }

    @Test
    void enabledConfigRejectsPlaceholdersAndAcceptsPem() throws Exception
    {
        WeChatPayProperties properties = validProperties();
        properties.setMchId("your-mch-id");
        assertThrows(IllegalStateException.class, () -> properties.validate("wx-real-appid"));

        WeChatPayProperties ready = validProperties();
        ready.validate("wx-real-appid");
        ready.toConfig();
    }

    @Test
    void escapedNewlinesInPemAreAccepted() throws Exception
    {
        WeChatPayProperties properties = validProperties();
        properties.setPrivateKey(properties.getPrivateKey().replace("\n", "\\n"));
        properties.setPublicKey(properties.getPublicKey().replace("\n", "\\n"));
        properties.validate("wx-real-appid");
        org.junit.jupiter.api.Assertions.assertTrue(ConfigSecrets.normalizePem(properties.getPrivateKey()).contains("\n"));
    }

    static WeChatPayProperties validProperties() throws Exception
    {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();
        WeChatPayProperties properties = new WeChatPayProperties();
        properties.setEnabled(true);
        properties.setMchId("1234567890");
        properties.setMerchantSerialNumber("5157F09EFDC096DE15EBE81A47057A72");
        properties.setPrivateKey(pem("PRIVATE KEY", pair.getPrivate().getEncoded()));
        properties.setPublicKeyId("PUB_KEY_ID_TEST_0001");
        properties.setPublicKey(pem("PUBLIC KEY", pair.getPublic().getEncoded()));
        properties.setApiV3Key("0123456789abcdef0123456789abcdef");
        properties.setNotifyUrl("https://example.com/wx/pay/notify");
        properties.setRefundNotifyUrl("https://example.com/wx/pay/refund/notify");
        properties.setExpireMinutes(120);
        return properties;
    }

    static String pem(String type, byte[] encoded)
    {
        String body = Base64.getMimeEncoder(64, new byte[] {'\n'}).encodeToString(encoded);
        return "-----BEGIN " + type + "-----\n" + body + "\n-----END " + type + "-----\n";
    }
}
