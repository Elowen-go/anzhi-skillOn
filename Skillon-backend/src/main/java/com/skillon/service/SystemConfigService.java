package com.skillon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skillon.entity.SystemConfig;

import java.util.Map;

public interface SystemConfigService extends IService<SystemConfig> {
    Map<String, String> getBasicConfig();
    Map<String, String> getEmailConfig();
    Map<String, String> getPaymentConfig();
    void updateBasicConfig(Map<String, String> config);
    void updateEmailConfig(Map<String, String> config);
    void updatePaymentConfig(Map<String, String> config);
    String getConfigValue(String key);
}
