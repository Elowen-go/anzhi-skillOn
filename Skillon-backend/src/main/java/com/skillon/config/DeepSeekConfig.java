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

    /**
     * 判断是否配置了可用于鉴权的 API Key。
     * 空值和示例占位值都视为未配置，避免向第三方发送无效请求。
     */
    public boolean isConfigured() {
        if (apiKey == null || apiKey.isBlank()) {
            return false;
        }

        String normalizedKey = apiKey.trim();
        return !normalizedKey.equalsIgnoreCase("your-deepseek-api-key-here")
                && !normalizedKey.equalsIgnoreCase("your_api_key_here");
    }
}
