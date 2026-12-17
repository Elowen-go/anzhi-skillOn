package com.skillon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {
    private String appId;
    private String privateKey;
    private String privateKeyFile;
    private String publicKey;
    private String gatewayUrl = "https://openapi.alipaydev.com/gateway.do";
    private String returnUrl;
    private String notifyUrl;
    private List<String> localReturnOrigins = List.of(
            "http://localhost:5173", "http://127.0.0.1:5173",
            "http://localhost:5174", "http://127.0.0.1:5174");

    public String getPrivateKey() {
        if (privateKey != null && !privateKey.isEmpty()) {
            return cleanPrivateKey(privateKey);
        }
        if (privateKeyFile != null && !privateKeyFile.isEmpty()) {
            try {
                byte[] bytes;
                try (var inputStream = new ClassPathResource(privateKeyFile.replace("classpath:", "")).getInputStream()) {
                    bytes = inputStream.readAllBytes();
                }
                String keyContent = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
                return cleanPrivateKey(keyContent);
            } catch (IOException e) {
                throw new RuntimeException("Failed to read private key file: " + privateKeyFile, e);
            }
        }
        return privateKey;
    }

    private String cleanPrivateKey(String rawKey) {
        if (rawKey == null || rawKey.isEmpty()) {
            return rawKey;
        }
        if (rawKey.charAt(0) == '\uFEFF') {
            rawKey = rawKey.substring(1);
        }
        rawKey = rawKey.trim();
        rawKey = rawKey.replace("-----BEGIN RSA PRIVATE KEY-----", "");
        rawKey = rawKey.replace("-----END RSA PRIVATE KEY-----", "");
        rawKey = rawKey.replace("-----BEGIN PRIVATE KEY-----", "");
        rawKey = rawKey.replace("-----END PRIVATE KEY-----", "");
        rawKey = rawKey.replace("\r\n", "");
        rawKey = rawKey.replace("\r", "");
        rawKey = rawKey.replace("\n", "");
        rawKey = rawKey.replace("\t", "");
        rawKey = rawKey.replace(" ", "");
        rawKey = rawKey.replaceAll("[\\p{Cntrl}]", "");
        rawKey = rawKey.replaceAll("[^A-Za-z0-9+/=]", "");
        return rawKey;
    }
}
