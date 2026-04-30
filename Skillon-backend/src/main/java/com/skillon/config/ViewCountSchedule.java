package com.skillon.config;

import com.skillon.service.ServiceService;
import com.skillon.service.ViewCountService;
import com.skillon.entity.ServiceEntity;
import com.skillon.mapper.SkillExchangeMapper;
import com.skillon.entity.SkillExchange;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class ViewCountSchedule {

    @Autowired
    private ServiceService serviceService;

    @Autowired
    private ViewCountService viewCountService;

    @Autowired
    private SkillExchangeMapper skillExchangeMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String SERVICE_VIEW_KEY_PREFIX = "view:service:";
    private static final String SKILL_EXCHANGE_VIEW_KEY_PREFIX = "view:skill_exchange:";

    /**
     * 每分钟执行一次，把Redis里的浏览次数刷到数据库
     */
    @Scheduled(cron = "0 * * * * ?")
    public void flushViewCounts() {
        // 刷新服务浏览次数
        flushServiceViewCounts();
        
        // 刷新技能交换浏览次数
        flushSkillExchangeViewCounts();
    }

    private void flushServiceViewCounts() {
        Set<String> keys = redisTemplate.keys(SERVICE_VIEW_KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            for (String key : keys) {
                Long id = Long.parseLong(key.replace(SERVICE_VIEW_KEY_PREFIX, ""));
                Long count = viewCountService.getServiceViewCount(id);
                if (count > 0) {
                    ServiceEntity service = serviceService.getById(id);
                    if (service != null) {
                        service.setViewCount(service.getViewCount() + count.intValue());
                        serviceService.updateById(service);
                        viewCountService.clearServiceViewCount(id);
                    }
                }
            }
        }
    }

    private void flushSkillExchangeViewCounts() {
        Set<String> keys = redisTemplate.keys(SKILL_EXCHANGE_VIEW_KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            for (String key : keys) {
                Long id = Long.parseLong(key.replace(SKILL_EXCHANGE_VIEW_KEY_PREFIX, ""));
                Long count = viewCountService.getSkillExchangeViewCount(id);
                if (count > 0) {
                    SkillExchange skillExchange = skillExchangeMapper.selectById(id);
                    if (skillExchange != null) {
                        skillExchange.setViewCount(skillExchange.getViewCount() + count.intValue());
                        skillExchangeMapper.updateById(skillExchange);
                        viewCountService.clearSkillExchangeViewCount(id);
                    }
                }
            }
        }
    }
}