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

    /**
     * 获取基础配置
     * @return 基础配置映射
     */
    @Override
    public Map<String, String> getBasicConfig() {
        return getConfigByType("basic");
    }

    /**
     * 获取邮箱配置
     * @return 邮箱配置映射
     */
    @Override
    public Map<String, String> getEmailConfig() {
        return getConfigByType("email");
    }

    /**
     * 获取支付配置
     * @return 支付配置映射
     */
    @Override
    public Map<String, String> getPaymentConfig() {
        return getConfigByType("payment");
    }

    /**
     * 根据配置类型获取配置映射
     * @param type 配置类型
     * @return 配置映射
     */
    private Map<String, String> getConfigByType(String type) {
        List<SystemConfig> configs = list(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigType, type));
        Map<String, String> result = new HashMap<>();
        for (SystemConfig config : configs) {
            result.put(config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    /**
     * 更新基础配置
     * @param config 基础配置映射
     */
    @Override
    public void updateBasicConfig(Map<String, String> config) {
        updateConfigByType("basic", config);
    }

    /**
     * 更新邮箱配置
     * @param config 邮箱配置映射
     */
    @Override
    public void updateEmailConfig(Map<String, String> config) {
        updateConfigByType("email", config);
    }

    /**
     * 更新支付配置
     * @param config 支付配置映射
     */
    @Override
    public void updatePaymentConfig(Map<String, String> config) {
        updateConfigByType("payment", config);
    }

    /**
     * 根据配置类型更新配置映射
     * @param type 配置类型
     * @param config 配置映射
     */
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

    /**
     * 根据配置键获取配置值
     * @param key 配置键
     * @return 配置值或null
     */
    @Override
    public String getConfigValue(String key) {
        SystemConfig config = getOne(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key));
        return config != null ? config.getConfigValue() : null;
    }
}
