package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.entity.SystemConfig;
import com.skillon.mapper.SystemConfigMapper;
import com.skillon.service.SystemConfigService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig> implements SystemConfigService {

    @Override
    public Map<String, String> getBasicConfig() {
        return getConfigByType("basic");
    }

    @Override
    public Map<String, String> getEmailConfig() {
        return getConfigByType("email");
    }

    @Override
    public Map<String, String> getPaymentConfig() {
        return getConfigByType("payment");
    }

    private Map<String, String> getConfigByType(String type) {
        List<SystemConfig> configs = list(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigType, type));
        Map<String, String> result = new HashMap<>();
        for (SystemConfig config : configs) {
            result.put(config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    @Override
    public void updateBasicConfig(Map<String, String> config) {
        updateConfigByType("basic", config);
    }

    @Override
    public void updateEmailConfig(Map<String, String> config) {
        updateConfigByType("email", config);
    }

    @Override
    public void updatePaymentConfig(Map<String, String> config) {
        updateConfigByType("payment", config);
    }

    private void updateConfigByType(String type, Map<String, String> config) {
        // 删除旧配置
        remove(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigType, type));
        // 添加新配置
        for (Map.Entry<String, String> entry : config.entrySet()) {
            SystemConfig systemConfig = new SystemConfig();
            systemConfig.setConfigKey(entry.getKey());
            systemConfig.setConfigValue(entry.getValue());
            systemConfig.setConfigType(type);
            save(systemConfig);
        }
    }

    @Override
    public String getConfigValue(String key) {
        SystemConfig config = getOne(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key));
        return config != null ? config.getConfigValue() : null;
    }
}
