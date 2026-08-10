package com.skillon.service.impl;

import com.skillon.service.ViewCountService;
import com.skillon.utils.RankUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ViewCountServiceImpl implements ViewCountService {
    
    private static final String SERVICE_VIEW_KEY_PREFIX = "view:service:";
    private static final String SKILL_EXCHANGE_VIEW_KEY_PREFIX = "view:skill_exchange:";
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private RankUtil rankUtil;
    
    /**
     * 增加服务的浏览次数
     * @param serviceId 服务ID
     */
    @Override
    public void incrementServiceViewCount(Long serviceId) {
        String key = SERVICE_VIEW_KEY_PREFIX + serviceId;
        try {
            redisTemplate.opsForValue().increment(key);
            redisTemplate.expire(key, 24, TimeUnit.HOURS);
            rankUtil.incrementServiceView(serviceId);
        } catch (RuntimeException ex) {
            log.debug("Service view counter unavailable for {}", serviceId, ex);
        }
    }
    
    /**
     * 增加技能交换的浏览次数
     * @param skillExchangeId 技能交换ID
     */
    @Override
    public void incrementSkillExchangeViewCount(Long skillExchangeId) {
        String key = SKILL_EXCHANGE_VIEW_KEY_PREFIX + skillExchangeId;
        try {
            redisTemplate.opsForValue().increment(key);
            redisTemplate.expire(key, 24, TimeUnit.HOURS);
            rankUtil.incrementSkillExchangeView(skillExchangeId);
        } catch (RuntimeException ex) {
            log.debug("Skill exchange view counter unavailable for {}", skillExchangeId, ex);
        }
    }
    
    /**
     * 获取服务的浏览次数
     * @param serviceId 服务ID
     * @return 服务的浏览次数
     */
    @Override
    public Long getServiceViewCount(Long serviceId) {
        String key = SERVICE_VIEW_KEY_PREFIX + serviceId;
        try {
            Object count = redisTemplate.opsForValue().get(key);
            return count != null ? Long.parseLong(count.toString()) : 0L;
        } catch (RuntimeException ex) {
            log.debug("Service view counter read unavailable for {}", serviceId, ex);
            return 0L;
        }
    }
    
    /**
     * 获取技能交换的浏览次数
     * @param skillExchangeId 技能交换ID
     * @return 技能交换的浏览次数
     */
    @Override
    public Long getSkillExchangeViewCount(Long skillExchangeId) {
        String key = SKILL_EXCHANGE_VIEW_KEY_PREFIX + skillExchangeId;
        try {
            Object count = redisTemplate.opsForValue().get(key);
            return count != null ? Long.parseLong(count.toString()) : 0L;
        } catch (RuntimeException ex) {
            log.debug("Skill exchange view counter read unavailable for {}", skillExchangeId, ex);
            return 0L;
        }
    }
    
    /**
     * 清除服务的浏览次数
     * @param serviceId 服务ID
     */
    @Override
    public void clearServiceViewCount(Long serviceId) {
        String key = SERVICE_VIEW_KEY_PREFIX + serviceId;
        try {
            redisTemplate.delete(key);
        } catch (RuntimeException ex) {
            log.debug("Service view counter clear unavailable for {}", serviceId, ex);
        }
    }
    
    /**
     * 清除技能交换的浏览次数
     * @param skillExchangeId 技能交换ID
     */
    @Override
    public void clearSkillExchangeViewCount(Long skillExchangeId) {
        String key = SKILL_EXCHANGE_VIEW_KEY_PREFIX + skillExchangeId;
        try {
            redisTemplate.delete(key);
        } catch (RuntimeException ex) {
            log.debug("Skill exchange view counter clear unavailable for {}", skillExchangeId, ex);
        }
    }
}
