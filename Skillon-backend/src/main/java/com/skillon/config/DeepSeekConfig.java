package com.skillon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "deepseek")
public class DeepSeekConfig {
    /**
     * DeepSeek API 密钥
     */
    private String apiKey;
    /**
     * DeepSeek API 基础URL
     */
    private String baseUrl = "https://api.deepseek.com";
    /**
     * DeepSeek API 模型
     */
    private String model = "deepseek-chat";
    /**
     * DeepSeek API 最大令牌数
     */
    private Integer maxTokens = 1000;
    /**
     * DeepSeek API 温度
     */
    private Double temperature = 0.7;
}
