package com.ebm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 文件上传配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ebm.upload")
public class UploadConfig {

    /** 上传根路径 */
    private String path = "./uploads";
}
