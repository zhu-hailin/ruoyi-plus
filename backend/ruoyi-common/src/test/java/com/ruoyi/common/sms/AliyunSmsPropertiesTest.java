package com.ruoyi.common.sms;

import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.Map;
import org.junit.jupiter.api.Test;
import com.ruoyi.common.exception.ServiceException;

class AliyunSmsPropertiesTest
{
    @Test
    void disabledConfigDoesNotRequireSecrets()
    {
        new AliyunSmsProperties().validate();
    }

    @Test
    void enabledConfigRejectsPlaceholders()
    {
        AliyunSmsProperties properties = configured();
        properties.setSignName("your-sign-name");
        assertThrows(IllegalStateException.class, properties::validate);
    }

    @Test
    void templateKeyMustBeConfiguredBeforeSend()
    {
        AliyunSmsProperties properties = configured();
        properties.setTemplates(Map.of("verify-code", "your-template-code"));
        assertThrows(ServiceException.class, () -> properties.requireTemplate("verify-code"));
        properties.setTemplates(Map.of("verify-code", "SMS_100000001"));
        org.junit.jupiter.api.Assertions.assertEquals("SMS_100000001", properties.requireTemplate("verify-code"));
    }

    private AliyunSmsProperties configured()
    {
        AliyunSmsProperties properties = new AliyunSmsProperties();
        properties.setEnabled(true);
        properties.setAccessKeyId("LTAI-test");
        properties.setAccessKeySecret("secret");
        properties.setEndpoint("dysmsapi.aliyuncs.com");
        properties.setSignName("测试签名");
        return properties;
    }
}
