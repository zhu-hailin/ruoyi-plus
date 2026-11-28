package com.ruoyi.common.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import com.ruoyi.common.exception.ServiceException;

class CosTemplateTest
{
    @Test
    void buildUrlFromRegionAndReadObjectKeyBack()
    {
        CosProperties properties = new CosProperties();
        properties.setBucketName("demo-1250000000");
        properties.setRegion("ap-guangzhou");
        properties.setDir("upload");
        CosTemplate template = new CosTemplate(null, properties);

        assertEquals("https://demo-1250000000.cos.ap-guangzhou.myqcloud.com/upload/a.png", template.getUrl("/upload/a.png"));
        assertEquals("upload/a.png", template.getObjectKey("https://demo-1250000000.cos.ap-guangzhou.myqcloud.com/upload/a.png?x=1"));
    }

    @Test
    void customDomainTakesPrecedence()
    {
        CosProperties properties = new CosProperties();
        properties.setBucketName("demo-1250000000");
        properties.setRegion("ap-guangzhou");
        properties.setDomain("https://cdn.example.com");
        CosTemplate template = new CosTemplate(null, properties);

        assertEquals("https://cdn.example.com/upload/a.png", template.getUrl("upload/a.png"));
        assertEquals("upload/a.png", template.getObjectKey("https://cdn.example.com/upload/a.png"));
    }

    @Test
    void enabledProviderRejectsPlaceholders()
    {
        CosProperties properties = new CosProperties();
        properties.setSecretId("your-secret-id");
        properties.setSecretKey("secret");
        properties.setRegion("ap-guangzhou");
        properties.setBucketName("demo-1250000000");
        assertThrows(IllegalStateException.class, properties::requireComplete);
    }

    @Test
    void emptyObjectKeyIsRejected()
    {
        CosProperties properties = new CosProperties();
        properties.setBucketName("demo-1250000000");
        properties.setRegion("ap-guangzhou");
        CosTemplate template = new CosTemplate(null, properties);
        assertThrows(ServiceException.class, () -> template.getUrl(" "));
    }
}
