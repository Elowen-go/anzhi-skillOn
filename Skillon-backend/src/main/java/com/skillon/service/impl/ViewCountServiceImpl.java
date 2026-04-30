package com.skillon.service.impl;

import com.skillon.service.ViewCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class ViewCountServiceImpl implements ViewCountService {
    
    private static final String SERVICE_VIEW_KEY_PREFIX = "view:service:";
    private static final String SKILL_EXCHANGE_VIEW_KEY_PREFIX = "view:skill_exchange:";
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Override
    public void incrementServiceViewCount(Long serviceId) {
        String key = SERVICE_VIEW_KEY_PREFIX + serviceId;
        redisTemplate.opsForValue().increment(key);
        // 设置过期时间24小时，防止长时间不访问的数据占用内存
        redisTemplate.expire(key, 24, TimeUnit.HOURS);
    }
    
    @Override
    public void incrementSkillExchangeViewCount(Long skillExchangeId) {
        String key = SKILL_EXCHANGE_VIEW_KEY_PREFIX + skillExchangeId;
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 24, TimeUnit.HOURS);
    }
    
    @Override
    public Long getServiceViewCount(Long serviceId) {
        String key = SERVICE_VIEW_KEY_PREFIX + serviceId;
        Object count = redisTemplate.opsForValue().get(key);
        return count != null ? Long.parseLong(count.toString()) : 0L;
    }
    
    @Override
    public Long getSkillExchangeViewCount(Long skillExchangeId) {
        String key = SKILL_EXCHANGE_VIEW_KEY_PREFIX + skillExchangeId;
        Object count = redisTemplate.opsForValue().get(key);
        return count != null ? Long.parseLong(count.toString()) : 0L;
    }
    
    @Override
    public void clearServiceViewCount(Long serviceId) {
        String key = SERVICE_VIEW_KEY_PREFIX + serviceId;
        redisTemplate.delete(key);
    }
    
    /**
     * 清除技能交换的浏览次数
     * @param skillExchangeId 技能交换ID
     */
    @Override
    public void clearSkillExchangeViewCount(Long skillExchangeId) {
        String key = SKILL_EXCHANGE_VIEW_KEY_PREFIX + skillExchangeId;
        redisTemplate.delete(key);
    }
}