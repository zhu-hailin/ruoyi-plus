package com.ruoyi.common.oss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class OssTemplateTest
{
    @Test
    void buildUrlFromEndpointAndReadObjectKeyBack()
    {
        OssProperties properties = new OssProperties();
        properties.setBucketName("demo-bucket");
        properties.setEndpoint("https://oss-cn-hangzhou.aliyuncs.com");
        properties.setDir("upload");
        OssTemplate template = new OssTemplate(null, properties);

        assertEquals("https://demo-bucket.oss-cn-hangzhou.aliyuncs.com/upload/a.png", template.getUrl("/upload/a.png"));
        assertEquals("upload/a.png", template.getObjectKey("https://demo-bucket.oss-cn-hangzhou.aliyuncs.com/upload/a.png?x=1"));
    }

    @Test
    void customDomainTakesPrecedence()
    {
        OssProperties properties = new OssProperties();
        properties.setBucketName("demo-bucket");
        properties.setEndpoint("https://oss-cn-hangzhou.aliyuncs.com");
        properties.setDomain("https://cdn.example.com");
        OssTemplate template = new OssTemplate(null, properties);

        assertEquals("https://cdn.example.com/upload/a.png", template.getUrl("upload/a.png"));
        assertEquals("upload/a.png", template.getObjectKey("https://cdn.example.com/upload/a.png"));
    }
}
